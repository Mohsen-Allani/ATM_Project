package account;

import javacard.framework.APDU;
import javacard.framework.Applet;
import javacard.framework.ISO7816;
import javacard.framework.ISOException;
import javacard.framework.OwnerPIN;
import javacard.framework.Util;

/** Bank card applet: stores the PIN, the balance and the last 10 transactions. */
public class MyAccount extends Applet {
	
    private static final byte CLA_ACCOUNT = (byte) 0xB0;
    private static final byte INS_DEPOSIT = 0x01;
    private static final byte INS_WITHDRAW = 0x02;
    private static final byte INS_GET_BALANCE = 0x03;
    private static final byte INS_VERIFY_PIN = 0x04;
    private static final byte INS_CHANGE_PIN = 0x05;
    private static final byte INS_GET_HISTORY = 0x06;
    private static final byte MAX_PIN_TRIES = 3;
    
    private static final short SW_PIN_VERIFICATION_REQUIRED = 0x6300;
    private OwnerPIN pin;
    private short balance;
    private static final short MAX_HISTORY_SIZE = 10;
    private Transaction[] history;
    private short historyIndex; 
    
    private static class Transaction {
        byte[] type;
        short amount;
        short id;

        private static short lastId = 0;
        public Transaction(byte[] type, short amount) {
            this.type = type;
            this.amount = amount;
            this.id = ++lastId; 
        }
    }

    private MyAccount() {
        pin = new OwnerPIN(MAX_PIN_TRIES, (byte) 4);
        pin.update(new byte[]{0,0,0,0}, (short) 0, (byte) 4); // default PIN: 0000
        balance = 0;
        history = new Transaction[MAX_HISTORY_SIZE];
        historyIndex = 0;
        register();
    }

    public static void install(byte bArray[], short bOffset, byte bLength) throws ISOException {
        new MyAccount();
    }

    public void process(APDU apdu) throws ISOException {
        byte[] buffer = apdu.getBuffer();

        if (selectingApplet()) return;

        if (buffer[ISO7816.OFFSET_CLA] != CLA_ACCOUNT) {
            ISOException.throwIt(ISO7816.SW_CLA_NOT_SUPPORTED);
        }
        
        // every other command is refused until the PIN is verified
        if (!pin.isValidated() && buffer[ISO7816.OFFSET_INS] != INS_VERIFY_PIN) {
            ISOException.throwIt(SW_PIN_VERIFICATION_REQUIRED);
        }

        switch (buffer[ISO7816.OFFSET_INS]) {
            case INS_VERIFY_PIN:
                verifyPin(apdu);
                
                break;
            case INS_DEPOSIT:
                deposit(apdu);
                break;
            case INS_WITHDRAW:
                withdraw(apdu);
                break;
            case INS_GET_BALANCE:
                getBalance(apdu);
                break;
            case INS_CHANGE_PIN:
            	changePin(apdu);
                break;
            case INS_GET_HISTORY:
            	getHistory(apdu);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }

    private void verifyPin(APDU apdu) {
        byte[] buffer = apdu.getBuffer();
        byte pinLength = buffer[ISO7816.OFFSET_LC];
        apdu.setIncomingAndReceive();
        if (pin.check(buffer, ISO7816.OFFSET_CDATA, pinLength)) {
            return;
        }
        // OwnerPIN counts the attempts and blocks the PIN after MAX_PIN_TRIES
        ISOException.throwIt(ISO7816.SW_WRONG_DATA);
    }
    
    private void deposit(APDU apdu) {
        byte[] buffer = apdu.getBuffer();
        apdu.setIncomingAndReceive();
        short amount = Util.getShort(buffer, ISO7816.OFFSET_CDATA);       
        short sum = (short)(balance + amount);
        balance = sum;
        addTransaction(new byte[] {'D', 'e', 'p', 'o', 's', 'i', 't'}, amount);
        
        apdu.setOutgoing();
        apdu.setOutgoingLength((short) 0); 
        ISOException.throwIt(ISO7816.SW_NO_ERROR);
    }
    
    private void withdraw(APDU apdu) {
        byte[] buffer = apdu.getBuffer();
        short dataLength = apdu.setIncomingAndReceive();
        if (dataLength != 2) {
            ISOException.throwIt((short) 0x6F01); 
        }
        short amount = Util.getShort(buffer, ISO7816.OFFSET_CDATA);
        if (amount < 0) {
            ISOException.throwIt((short) 0x6F02);
        }

        if (amount > balance) {
            ISOException.throwIt((short) 0x6F03); 
        }
        balance -= amount;
        addTransaction(new byte[] {'W', 'i', 't', 'h', 'd', 'r', 'a', 'w'}, amount);
        
        apdu.setOutgoing();
        apdu.setOutgoingLength((short) 0); 
        ISOException.throwIt(ISO7816.SW_NO_ERROR);
    }


    private void getBalance(APDU apdu) {
        byte[] buffer = apdu.getBuffer();
        // the balance is sent on 2 bytes, the reader puts them back together
        buffer[0] = (byte) (balance >> 8); 
        buffer[1] = (byte) (balance & 0xFF); 
        apdu.setOutgoingAndSend((short) 0, (short) 2);
    }
    
    private void changePin(APDU apdu) {
        byte[] buffer = apdu.getBuffer();
        if (!pin.isValidated()) {
            ISOException.throwIt(SW_PIN_VERIFICATION_REQUIRED);
        }
         
        short dataLength = apdu.setIncomingAndReceive();
        if (dataLength != 4) {
            ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
        }

        pin.update(buffer, ISO7816.OFFSET_CDATA, (byte) dataLength);
        
        apdu.setOutgoing();
        apdu.setOutgoingLength((short) 1);
        buffer[0] = (byte) 0x90;
        apdu.sendBytes((short) 0, (short) 1);
        
    }
    private void addTransaction(byte[] type, short amount) {
        if (historyIndex < MAX_HISTORY_SIZE) {
            history[historyIndex] = new Transaction(type, amount);
            historyIndex++;
        } else {
            for (short i = 1; i < MAX_HISTORY_SIZE; i++) {
            	history[(short)(i - 1)] = history[(short)i];
            }
            history[MAX_HISTORY_SIZE - 1] = new Transaction(type, amount);
        }
    }
    private void getHistory(APDU apdu) {
        byte[] buffer = apdu.getBuffer();
        short totalLength = 0;

        for (short i = 0; i < historyIndex; i++) {
            Transaction t = history[i];
            totalLength += 2; // id (short)
            totalLength += t.type.length; // type
            totalLength += 2; // amount (short)
        }
        
        apdu.setOutgoing();
        apdu.setOutgoingLength(totalLength);
        
        short offset = 0; 
        for (short i = 0; i < historyIndex; i++) {
            Transaction t = history[i];            
            buffer[offset] = (byte) (t.id >> 8); 
            buffer[(short) (offset + 1)] = (byte) (t.id & 0xFF); 
            offset += 2;
            Util.arrayCopyNonAtomic(t.type, (short) 0, buffer, offset, (short) t.type.length);
            offset += t.type.length;
            buffer[offset] = (byte) (t.amount >> 8); 
            buffer[(short) (offset + 1)] = (byte) (t.amount & 0xFF); 
            offset += 2;
        }       
        apdu.sendBytes((short) 0, totalLength);
    }
}
