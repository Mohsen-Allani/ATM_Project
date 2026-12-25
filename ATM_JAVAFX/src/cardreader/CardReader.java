package cardreader;

import com.sun.javacard.apduio.CadT1Client;
import com.sun.javacard.apduio.CadTransportException;
import com.sun.javacard.apduio.Apdu;
import java.net.Socket;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;

/** Card reader: builds the APDU commands, sends them to the card and reads the answers. */
public class CardReader {
    private static final byte CLA_ACCOUNT = (byte) 0xB0;
    private static final byte INS_DEPOSIT = 0x01;
    private static final byte INS_WITHDRAW = 0x02;
    private static final byte INS_GET_BALANCE = 0x03;
    private static final byte INS_VERIFY_PIN = 0x04;
    private static final byte INS_CHANGE_PIN = 0x05;
    private static final byte INS_GET_HISTORY = 0x06;

    static CadT1Client cad;

    public void connect() {
        Socket socket;
        try {
            socket = new Socket("localhost", 9025);
            socket.setTcpNoDelay(true);
            BufferedInputStream input = new BufferedInputStream(socket.getInputStream());
            BufferedOutputStream output = new BufferedOutputStream(socket.getOutputStream());
            cad = new CadT1Client(input, output);
        } catch (Exception e) {
            System.out.println("Could not connect to the card simulator");
            return;
        }
    }

    public void powerUp() {
        try {
            cad.powerUp();
        } catch (Exception e) {
            System.out.println("Could not power up the card");
            return;
        }
    }

    public void powerDown() {
        try {
            cad.powerDown();
        } catch (Exception e) {
            System.out.println("Could not power down the card");
            return;
        }
    }

    public void select() {
        Apdu apdu = new Apdu();
        apdu.command[Apdu.CLA] = 0x00;
        apdu.command[Apdu.INS] = (byte) 0xA4;
        apdu.command[Apdu.P1] = 0x04;
        apdu.command[Apdu.P2] = 0x00;
        byte[] appletAID = { 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09, 0x00, 0x00 };
        apdu.setDataIn(appletAID);

        try {
            cad.exchangeApdu(apdu);
        } catch (IOException | CadTransportException e) {
            e.printStackTrace();
        }
        if (apdu.getStatus() != 0x9000) {
            System.out.println("Could not select the applet");
            System.exit(1);
        }
    }

    public int getBalance() {
        Apdu apdu = new Apdu();
        apdu.command[Apdu.CLA] = CLA_ACCOUNT;
        apdu.command[Apdu.P1] = 0x00;
        apdu.command[Apdu.P2] = 0x00;
        apdu.setLe(0x7f);
        apdu.command[Apdu.INS] = INS_GET_BALANCE;

        int balance = -1;
        try {
            cad.exchangeApdu(apdu);
        } catch (IOException | CadTransportException e3) {
            e3.printStackTrace();
        }
        if (apdu.getStatus() != 0x9000) {
            System.out.println("Could not read the balance");
        } else {
            balance = (apdu.dataOut[0] << 8) | (apdu.dataOut[1] & 0xFF);
        }
        return balance;
    }

    public void deposit(int amount) {
        Apdu apdu = new Apdu();
        apdu.command[Apdu.CLA] = CLA_ACCOUNT;
        apdu.command[Apdu.P1] = 0x00;
        apdu.command[Apdu.P2] = 0x00;
        apdu.setLe(0x7f);
        apdu.setLc(2);
        apdu.dataIn = new byte[2];
        apdu.dataIn[0] = (byte) ((amount >> 8) & 0xFF);
        apdu.dataIn[1] = (byte) (amount & 0xFF);
        apdu.command[Apdu.INS] = INS_DEPOSIT;
        try {
            cad.exchangeApdu(apdu);
        } catch (IOException | CadTransportException e3) {
            e3.printStackTrace();
        }
        if (apdu.getStatus() != 0x9000) {
            System.out.println("The card refused the operation");
        }
    }

    public void withdraw(int amount) {
        Apdu apdu = new Apdu();
        apdu.command[Apdu.CLA] = CLA_ACCOUNT;
        apdu.command[Apdu.P1] = 0x00;
        apdu.command[Apdu.P2] = 0x00;
        apdu.setLe(0x7f);
        apdu.setLc(2);
        apdu.command[Apdu.INS] = INS_WITHDRAW;

        apdu.dataIn = new byte[2];
        apdu.dataIn[0] = (byte) ((amount >> 8) & 0xFF);
        apdu.dataIn[1] = (byte) (amount & 0xFF);

        try {
            cad.exchangeApdu(apdu);
        } catch (IOException | CadTransportException e3) {
            e3.printStackTrace();
        }
        if (apdu.getStatus() != 0x9000) {
            System.out.println("The card refused the operation");
        }
    }

    public boolean verifyPin(String pin) {
        Apdu apdu = new Apdu();
        apdu.command[Apdu.CLA] = CLA_ACCOUNT;
        apdu.command[Apdu.P1] = 0x00;
        apdu.command[Apdu.P2] = 0x00;
        apdu.setLe(0x7f);
        apdu.setLc(0x04);
        apdu.command[Apdu.INS] = INS_VERIFY_PIN;

        byte[] pinBytes = new byte[pin.length()];
        for (int i = 0; i < pin.length(); i++) {
            int pinInt = Character.getNumericValue(pin.charAt(i));
            pinBytes[i] = (byte) pinInt;
        }

        apdu.dataIn = new byte[pinBytes.length];
        System.out.println();
        for (int i = 0; i < pinBytes.length; i++) {
            apdu.dataIn[i] = pinBytes[i];
        }
        try {
            cad.exchangeApdu(apdu);
            if (apdu.getStatus() != 0x9000) {
                return false;
            }
        } catch (IOException | CadTransportException e3) {
            e3.printStackTrace();
            return false;
        }

        return true;
    }

    public boolean changePin(String pin) {
        Apdu apdu = new Apdu();
        apdu.command[Apdu.CLA] = CLA_ACCOUNT;
        apdu.command[Apdu.P1] = 0x00;
        apdu.command[Apdu.P2] = 0x00;
        apdu.setLe(0x7f);
        apdu.setLc(0x04);
        apdu.command[Apdu.INS] = INS_CHANGE_PIN;

        byte[] pinBytes = new byte[pin.length()];
        for (int i = 0; i < pin.length(); i++) {
            int pinInt = Character.getNumericValue(pin.charAt(i));
            pinBytes[i] = (byte) pinInt;
        }

        apdu.dataIn = new byte[pin.length()];
        for (int i = 0; i < pinBytes.length; i++) {
            apdu.dataIn[i] = pinBytes[i];
        }
        try {
            cad.exchangeApdu(apdu);
            if (apdu.getStatus() != 0x9000) {
                return false;
            }
        } catch (IOException | CadTransportException e3) {
            e3.printStackTrace();
        }
        return true;
    }

    public class Transaction {
        String type;
        int amount;
        int id;
        public Transaction(String type, int amount, int id) {
            this.type = type;
            this.amount = amount;
            this.id = id;
        }
        public String getType() {
            return type;
        }
        public int getId() {
            return id;
        }
        public int getAmount() {
            return amount;
        }
    }

    public Transaction[] getHistory() {
        Apdu apdu = new Apdu();
        apdu.command[Apdu.CLA] = CLA_ACCOUNT;
        apdu.command[Apdu.P1] = 0x00;
        apdu.command[Apdu.P2] = 0x00;
        apdu.setLe(0x7f);
        apdu.setLc(0);
        apdu.command[Apdu.INS] = INS_GET_HISTORY;

        try {
            cad.exchangeApdu(apdu);
        } catch (IOException | CadTransportException e) {
            e.printStackTrace();
            return null;
        }
        if (apdu.getStatus() == 0x9000) {
            Transaction[] history = new Transaction[10];
            int offset = 0;
            int i = 0;
            if (apdu.dataOut == null || apdu.dataOut.length == 0) {
                return history;
            }
            while (offset < apdu.dataOut.length) {
                short id = (short) (((apdu.dataOut[offset] & 0xFF) << 8) | (apdu.dataOut[offset + 1] & 0xFF));
                offset += 2;
                int firstLetter = apdu.dataOut[offset];

                String type = "";
                if (firstLetter == 'D') {
                    type = "Deposit";
                    offset += 7;
                } else if (firstLetter == 'W') {
                    type = "Withdraw";
                    offset += 8;
                }
                short amount = (short) (((apdu.dataOut[offset] & 0xFF) << 8) | (apdu.dataOut[offset + 1] & 0xFF));
                offset += 2;
                Transaction transaction = new Transaction(type, amount, id);
                history[i] = transaction;
                i++;
            }
            return history;
        }
        return null;
    }
}
