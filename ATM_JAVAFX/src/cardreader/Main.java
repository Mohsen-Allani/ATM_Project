package cardreader;

/** Tests the card without the screens: PIN, deposits, withdrawal and history. */
public class Main {

    public static void main(String[] args) {
        CardReader cardReader = new CardReader();
        cardReader.connect();
        cardReader.powerUp();
        cardReader.select();
        cardReader.verifyPin("0000");
        cardReader.changePin("1234");
        cardReader.verifyPin("1234");
        System.out.println("Balance at the start");
        System.out.println(cardReader.getBalance());
        cardReader.deposit(700);
        System.out.println("Balance after depositing 700");
        System.out.println(cardReader.getBalance());
        cardReader.deposit(200);
        System.out.println("Balance after depositing 200");
        System.out.println(cardReader.getBalance());

        cardReader.withdraw(500);
        System.out.println("Balance after withdrawing 500");
        System.out.println(cardReader.getBalance());

        for (CardReader.Transaction t : cardReader.getHistory()) {
            if (t != null) {
                System.out.println(t.getId() + " " + t.getType() + " " + t.getAmount());
            }
        }
        cardReader.powerDown();
    }
}
