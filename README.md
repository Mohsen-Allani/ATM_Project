# ATM simulator with a Java Card

A bank ATM in JavaFX that talks to a Java Card applet. The PIN, the balance and the transaction history are stored on the card, and the screen only shows what the card answers.

![Demo of the ATM simulator](docs/demo.gif)

[Watch the demo in full quality](docs/demo.mp4)

## What it does

- Checks a 4-digit PIN and locks the card after 3 wrong attempts
- Deposits and withdraws money, and refuses invalid amounts and overdrafts
- Shows the balance and the last 10 transactions
- Exports the transactions to a PDF

| | |
|---|---|
| ![Welcome screen](docs/screenshots/welcome.png) | ![PIN screen](docs/screenshots/pin.png) |
| ![Menu](docs/screenshots/menu.png) | ![Deposit screen](docs/screenshots/deposit.png) |
| ![Withdrawal screen](docs/screenshots/withdraw.png) | ![Balance screen](docs/screenshots/balance.png) |
| ![Transaction summary](docs/screenshots/summary.png) | ![Access denied screen](docs/screenshots/access-denied.png) |

## How it works

The JavaFX application (`ATM_JAVAFX`) opens a socket to the card simulator on port 9025 and sends APDU commands, the short messages used by smart cards. The applet (`ATM_CARD`) executes them and answers with data and a status code.

| Command | Bytes | Data |
|---|---|---|
| Deposit | `B0 01 00 00 02` | amount, 2 bytes |
| Withdraw | `B0 02 00 00 02` | amount, 2 bytes |
| Read the balance | `B0 03 00 00` | |
| Check the PIN | `B0 04 00 00 04` | 4 digits |
| Change the PIN | `B0 05 00 00 04` | 4 digits |
| Read the history | `B0 06 00 00` | |

`90 00` means success. A wrong PIN returns `6A 80`, and any command sent before the PIN returns `63 00`. The balance is a signed 2-byte number, so it cannot exceed 32767 DT. Changing the PIN is available on the card but has no screen in the application.

## Run it

You need:

- JDK 17 and the [JavaFX SDK 17](https://gluonhq.com/products/javafx/)
- Java Card Development Kit 2.2.2 (`cref`, `apdutool` and `apduio.jar`)
- [iText 8.0.3](https://github.com/itext/itext-java): `kernel`, `layout`, `io`, `commons` and `bouncy-castle-connector`, with `slf4j-api` 1.7.36
- Eclipse, to open the two projects

Clone the repository into a folder without spaces in its path, otherwise JavaFX does not load the title font.

1. Load the applet. Start the card simulator:

   ```
   cref -o card.eeprom
   ```

   In a second terminal, from `ATM_CARD/src/account/javacard`:

   ```
   apdutool cap-download.script
   ```

2. Install the applet. Start the simulator again, then run the second script:

   ```
   cref -i card.eeprom -o card.eeprom
   ```
   ```
   apdutool create-MyAccount.script
   ```

3. Start the simulator once more and leave it running:

   ```
   cref -i card.eeprom -o card.eeprom
   ```

4. In Eclipse, import `ATM_JAVAFX`, set the library paths in its build path to your own folders, and run `application.Main` with these VM arguments:

   ```
   --module-path "path/to/javafx-sdk-17/lib" --add-modules javafx.controls,javafx.fxml
   ```

The default PIN is `0000`. The PDF is saved as `transactions.pdf` in the folder the application runs from. To start again with a new card, repeat the steps from the first one.

## Structure

```
ATM_CARD/src/account/MyAccount.java        the applet: PIN, balance, history
ATM_CARD/src/account/javacard/             compiled applet and installation scripts
ATM_JAVAFX/src/application/                screens and their controller
ATM_JAVAFX/src/cardreader/CardReader.java  card reader: builds and sends the commands
ATM_JAVAFX/src/cardreader/Main.java        test of the card without the screens
ATM_JAVAFX/src/pdf/PdfTransaction.java     PDF export
```

## Authors

[Mohsen Allani](https://github.com/Mohsen-Allani) and [Mariem Boughizene](https://github.com/Boug-Mariem), December 2024.

The title font is Gagalin by Iordanis Passas (Fontfabric).
