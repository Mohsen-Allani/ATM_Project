package application;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import cardreader.CardReader;
import pdf.PdfTransaction;
import javafx.scene.input.MouseEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/** Controls every ATM screen and sends the user's actions to the card reader. */
public class MainSceneController {
	private final CardReader cardReader = new CardReader();
	private int attemptsLeft=3;
	// the card stores the balance as a signed 2-byte number
	private static final int MAX_BALANCE=32767;
	public MainSceneController() {
		cardReader.connect();
		cardReader.powerUp();
		cardReader.select();
	}
	private String enteredPin="";

	// screens
	@FXML
	private AnchorPane welcome;
	@FXML
	private AnchorPane enterPin;
	@FXML
	private AnchorPane menu;
	@FXML
	private AnchorPane balance;
	@FXML
	private AnchorPane deposit;
	@FXML
	private AnchorPane withdrawal;
	@FXML
	private AnchorPane summary;
	@FXML
	private AnchorPane accessDenied;

	// welcome screen
	@FXML
	private ImageView insert_btn;
	@FXML
	private ImageView insert_btn2;

	// PIN screen
	@FXML
	private ImageView password_0;
	@FXML
	private ImageView password_1;
	@FXML
	private ImageView password_2;
	@FXML
	private ImageView password_3;
	@FXML
	private ImageView password_4;
	@FXML
	private ImageView digit1_btn;
	@FXML
	private ImageView digit2_btn;
	@FXML
	private ImageView digit3_btn;
	@FXML
	private ImageView digit4_btn;
	@FXML
	private ImageView digit5_btn;
	@FXML
	private ImageView digit6_btn;
	@FXML
	private ImageView digit7_btn;
	@FXML
	private ImageView digit8_btn;
	@FXML
	private ImageView digit9_btn;
	@FXML
	private ImageView digit0_btn;
	@FXML
	private ImageView digit1_btn2;
	@FXML
	private ImageView digit2_btn2;
	@FXML
	private ImageView digit3_btn2;
	@FXML
	private ImageView digit4_btn2;
	@FXML
	private ImageView digit5_btn2;
	@FXML
	private ImageView digit6_btn2;
	@FXML
	private ImageView digit7_btn2;
	@FXML
	private ImageView digit8_btn2;
	@FXML
	private ImageView digit9_btn2;
	@FXML
	private ImageView digit0_btn2;
	@FXML
	private ImageView play_btn;
	@FXML
	private ImageView clear_pin_btn;
	@FXML
	private ImageView play_btn2;
	@FXML
	private ImageView clear_pin_btn2;

	// menu
	@FXML
	private ImageView eject_btn;
	@FXML
	private ImageView eject_btn2;
	@FXML
	private ImageView summary_btn;
	@FXML
	private ImageView summary_btn2;
	@FXML
	private ImageView withdraw_btn;
	@FXML
	private ImageView withdraw_btn2;
	@FXML
	private ImageView balance_btn;
	@FXML
	private ImageView balance_btn2;
	@FXML
	private ImageView deposit_btn2;
	@FXML
	private ImageView deposit_btn;

	// balance screen
	@FXML
	private Label balance_amount;
	@FXML
	private ImageView balance_back_btn2;
	@FXML
	private ImageView balance_back_btn;

	@FXML
	private TableView<CardReader.Transaction> summary_table;
	@FXML
	private TableColumn<CardReader.Transaction, Integer> id_col ;
	@FXML
	private TableColumn<CardReader.Transaction, String> type_col;
	@FXML
	private TableColumn<CardReader.Transaction, Integer> amount_col;

	// ---------- Welcome screen ----------
	public void openEnterPin(MouseEvent event) {
		welcome.setVisible(false);
		enterPin.setVisible(true);
	}
	public void insertEntered(MouseEvent event) {
		insert_btn.setVisible(false);
		insert_btn2.setVisible(true);
	}
	public void insertExited(MouseEvent event) {
		insert_btn2.setVisible(false);
		insert_btn.setVisible(true);
	}

	// ---------- PIN screen ----------
	public void digit1Entered(MouseEvent event) {
		digit1_btn.setVisible(false);
		digit1_btn2.setVisible(true);
	}
	public void digit1Exited(MouseEvent event) {
		digit1_btn2.setVisible(false);
		digit1_btn.setVisible(true);
	}
	public void digit2Entered(MouseEvent event) {
		digit2_btn.setVisible(false);
		digit2_btn2.setVisible(true);
	}
	public void digit2Exited(MouseEvent event) {
		digit2_btn2.setVisible(false);
		digit2_btn.setVisible(true);
	}
	public void digit3Entered(MouseEvent event) {
		digit3_btn.setVisible(false);
		digit3_btn2.setVisible(true);
	}
	public void digit3Exited(MouseEvent event) {
		digit3_btn2.setVisible(false);
		digit3_btn.setVisible(true);
	}
	public void digit4Entered(MouseEvent event) {
		digit4_btn.setVisible(false);
		digit4_btn2.setVisible(true);
	}
	public void digit4Exited(MouseEvent event) {
		digit4_btn2.setVisible(false);
		digit4_btn.setVisible(true);
	}
	public void digit5Entered(MouseEvent event) {
		digit5_btn.setVisible(false);
		digit5_btn2.setVisible(true);
	}
	public void digit5Exited(MouseEvent event) {
		digit5_btn2.setVisible(false);
		digit5_btn.setVisible(true);
	}
	public void digit6Entered(MouseEvent event) {
		digit6_btn.setVisible(false);
		digit6_btn2.setVisible(true);
	}
	public void digit6Exited(MouseEvent event) {
		digit6_btn2.setVisible(false);
		digit6_btn.setVisible(true);
	}
	public void digit7Entered(MouseEvent event) {
		digit7_btn.setVisible(false);
		digit7_btn2.setVisible(true);
	}
	public void digit7Exited(MouseEvent event) {
		digit7_btn2.setVisible(false);
		digit7_btn.setVisible(true);
	}
	public void digit8Entered(MouseEvent event) {
		digit8_btn.setVisible(false);
		digit8_btn2.setVisible(true);
	}
	public void digit8Exited(MouseEvent event) {
		digit8_btn2.setVisible(false);
		digit8_btn.setVisible(true);
	}
	public void digit9Entered(MouseEvent event) {
		digit9_btn.setVisible(false);
		digit9_btn2.setVisible(true);
	}
	public void digit9Exited(MouseEvent event) {
		digit9_btn2.setVisible(false);
		digit9_btn.setVisible(true);
	}
	public void digit0Entered(MouseEvent event) {
		digit0_btn.setVisible(false);
		digit0_btn2.setVisible(true);
	}
	public void digit0Exited(MouseEvent event) {
		digit0_btn2.setVisible(false);
		digit0_btn.setVisible(true);
	}
	public void playEntered(MouseEvent event) {
		play_btn.setVisible(false);
		play_btn2.setVisible(true);
	}
	public void playExited(MouseEvent event) {
		play_btn2.setVisible(false);
		play_btn.setVisible(true);
	}
	public void clearEntered(MouseEvent event) {
		clear_pin_btn.setVisible(false);
		clear_pin_btn2.setVisible(true);
	}
	public void clearExited(MouseEvent event) {
		clear_pin_btn2.setVisible(false);
		clear_pin_btn.setVisible(true);
	}

	public void typeDigit0(MouseEvent event) {
		addDigit("0");
	}
	public void typeDigit1(MouseEvent event) {
		addDigit("1");
	}
	public void typeDigit2(MouseEvent event) {
		addDigit("2");
	}
	public void typeDigit3(MouseEvent event) {
		addDigit("3");
	}
	public void typeDigit4(MouseEvent event) {
		addDigit("4");
	}
	public void typeDigit5(MouseEvent event) {
		addDigit("5");
	}
	public void typeDigit6(MouseEvent event) {
		addDigit("6");
	}
	public void typeDigit7(MouseEvent event) {
		addDigit("7");
	}
	public void typeDigit8(MouseEvent event) {
		addDigit("8");
	}
	public void typeDigit9(MouseEvent event) {
		addDigit("9");
	}
	private void addDigit(String digit) {
		if(enteredPin.length()==4) {
			showErrorDialog("Invalid PIN", "The PIN cannot exceed 4 digits.");
			restart();
		}
		else {
			enteredPin=enteredPin+digit;
			showStars();
		}
	}
	public void restart() {
		enteredPin="";
		password_0.setVisible(true);
		password_1.setVisible(false);
		password_2.setVisible(false);
		password_3.setVisible(false);
		password_4.setVisible(false);
	}
	public void clearPin(MouseEvent event) {
		restart();
	}
	private void showStars() {
		int length=enteredPin.length();
		if(length==4) {
			password_3.setVisible(false);
			password_4.setVisible(true);
		}
		if(length==3) {
			password_2.setVisible(false);
			password_3.setVisible(true);
		}
		if(length==2) {
			password_1.setVisible(false);
			password_2.setVisible(true);
		}
		if(length==1) {
			password_0.setVisible(false);
			password_1.setVisible(true);
		}
	}
	public void play(MouseEvent event) {
		if(enteredPin.length()!=4) {
			showErrorDialog("Invalid PIN", "PIN must be 4 digits. Please enter a valid PIN.");
		}
		else {
			boolean accepted=cardReader.verifyPin(enteredPin);
			if(accepted) {
				enteredPin="";
				attemptsLeft=3;
				restart();
				enterPin.setVisible(false);
				menu.setVisible(true);
			}
			else {
				attemptsLeft--;
				// the card stays blocked after 3 wrong attempts
				if(attemptsLeft<=0) {
					showErrorDialog("Invalid PIN", "You have exceeded the maximum number of attempts.\nThe card will be retained by the reader.");
					restart();
					enterPin.setVisible(false);
					accessDenied.setVisible(true);
				}
				else {
					showErrorDialog("Incorrect PIN.", "You can try "+attemptsLeft+" more time(s).");
					restart();
				}
			}
		}
	}
	public void deniedToWelcome(MouseEvent event) {
		accessDenied.setVisible(false);
		welcome.setVisible(true);
	}

	// ---------- Menu ----------

	@FXML
	public void openBalance(MouseEvent event) {
		menu.setVisible(false);
		balance.setVisible(true);
		int currentBalance=cardReader.getBalance();
		balance_amount.setText(String.valueOf(currentBalance)+" DT");
	}
	public void openSummary(MouseEvent event) {
		menu.setVisible(false);
		summary.setVisible(true);
		CardReader.Transaction[] history=cardReader.getHistory();
		List<CardReader.Transaction> filteredList = Arrays.stream(history)
		        .filter(Objects::nonNull)
		        .collect(Collectors.toList());

		ObservableList<CardReader.Transaction> transactionList = FXCollections.observableArrayList(filteredList);
		summary_table.setItems(transactionList);
		id_col.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getId()).asObject());
		type_col.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getType()));
		amount_col.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getAmount()).asObject());
	}
	public void openWithdrawal(MouseEvent event) {
		menu.setVisible(false);
		withdrawal.setVisible(true);
	}
	public void openDeposit(MouseEvent event) {
		menu.setVisible(false);
		deposit.setVisible(true);
	}
	public void menuToWelcome(MouseEvent event) {
		menu.setVisible(false);
		welcome.setVisible(true);

	}
	public void ejectEntered(MouseEvent event) {
		eject_btn.setVisible(false);
		eject_btn2.setVisible(true);
	}
	public void ejectExited(MouseEvent event) {
		eject_btn2.setVisible(false);
		eject_btn.setVisible(true);
	}
	public void depositEntered(MouseEvent event) {
		deposit_btn.setVisible(false);
		deposit_btn2.setVisible(true);
	}
	public void depositExited(MouseEvent event) {
		deposit_btn2.setVisible(false);
		deposit_btn.setVisible(true);
	}
	public void withdrawEntered(MouseEvent event) {
		withdraw_btn.setVisible(false);
		withdraw_btn2.setVisible(true);
	}
	public void withdrawExited(MouseEvent event) {
		withdraw_btn2.setVisible(false);
		withdraw_btn.setVisible(true);
	}
	public void balanceEntered(MouseEvent event) {
		balance_btn.setVisible(false);
		balance_btn2.setVisible(true);
	}
	public void balanceExited(MouseEvent event) {
		balance_btn2.setVisible(false);
		balance_btn.setVisible(true);
	}
	public void summaryEntered(MouseEvent event) {
		summary_btn.setVisible(false);
		summary_btn2.setVisible(true);
	}
	public void summaryExited(MouseEvent event) {
		summary_btn2.setVisible(false);
		summary_btn.setVisible(true);
	}

	// ---------- Balance screen ----------
	@FXML
	private ImageView balance_eject_btn;
	@FXML
	private ImageView balance_eject_btn2;

	public void balanceToWelcome(MouseEvent event) {
		balance.setVisible(false);
		welcome.setVisible(true);
	}
	public void balanceEjectEntered(MouseEvent event) {
		balance_eject_btn.setVisible(false);
		balance_eject_btn2.setVisible(true);
	}
	public void balanceEjectExited(MouseEvent event) {
		balance_eject_btn2.setVisible(false);
		balance_eject_btn.setVisible(true);
	}

	public void balanceToMenu(MouseEvent event) {
		balance.setVisible(false);
		menu.setVisible(true);
	}
	public void balanceBackEntered(MouseEvent event) {
		balance_back_btn.setVisible(false);
		balance_back_btn2.setVisible(true);
	}
	public void balanceBackExited(MouseEvent event) {
		balance_back_btn2.setVisible(false);
		balance_back_btn.setVisible(true);
	}

	// ---------- Deposit screen ----------
	@FXML
	private ImageView deposit_back_btn2;
	@FXML
	private ImageView deposit_back_btn;
	@FXML
	private ImageView confirm_deposit_btn;
	@FXML
	private ImageView confirm_deposit_btn2;
	@FXML
	private TextField deposit_amount;
	@FXML
	private ImageView deposit_eject_btn;
	@FXML
	private ImageView deposit_eject_btn2;

	public void depositToWelcome(MouseEvent event) {
		deposit.setVisible(false);
		welcome.setVisible(true);
	}
	public void depositEjectEntered(MouseEvent event) {
		deposit_eject_btn.setVisible(false);
		deposit_eject_btn2.setVisible(true);
	}
	public void depositEjectExited(MouseEvent event) {
		deposit_eject_btn2.setVisible(false);
		deposit_eject_btn.setVisible(true);
	}

	public void depositBackEntered(MouseEvent event) {
		deposit_back_btn.setVisible(false);
		deposit_back_btn2.setVisible(true);
	}
	public void depositBackExited(MouseEvent event) {
		deposit_back_btn2.setVisible(false);
		deposit_back_btn.setVisible(true);
	}
	public void confirmDepositEntered(MouseEvent event) {
		confirm_deposit_btn.setVisible(false);
		confirm_deposit_btn2.setVisible(true);
	}
	public void confirmDepositExited(MouseEvent event) {
		confirm_deposit_btn2.setVisible(false);
		confirm_deposit_btn.setVisible(true);
	}
	public void deposit(MouseEvent event) {
		String amountText=deposit_amount.getText();
		if(isInteger(amountText)) {
			int amount = Integer.parseInt(amountText);
			if(amount<=0 || amount>MAX_BALANCE-cardReader.getBalance()) {
				showErrorDialog("Invalid Amount", "The amount must be positive and the balance cannot exceed "+MAX_BALANCE+" DT.");
			}
			else {
				cardReader.deposit(amount);
				showInfoDialog("Transaction Successful", "Your deposit has been completed successfully.");
			}
			deposit_amount.setText("");
		}
		else {
			deposit_amount.setText("");
			showErrorDialog("Invalid Amount", "Please check the entered amount and try again.");
		}
	}
	public void depositToMenu(MouseEvent event) {
		deposit_amount.setText("");
		deposit.setVisible(false);
		menu.setVisible(true);
	}

	// ---------- Withdrawal screen ----------
	@FXML
	private ImageView withdrawal_back_btn2;
	@FXML
	private ImageView withdrawal_back_btn;
	@FXML
	private ImageView confirm_withdrawal_btn;
	@FXML
	private ImageView confirm_withdrawal_btn2;
	@FXML
	private TextField withdrawal_amount;
	@FXML
	private ImageView withdrawal_eject_btn;
	@FXML
	private ImageView withdrawal_eject_btn2;

	public void withdrawalToWelcome(MouseEvent event) {
		withdrawal.setVisible(false);
		welcome.setVisible(true);
	}
	public void withdrawalEjectEntered(MouseEvent event) {
		withdrawal_eject_btn.setVisible(false);
		withdrawal_eject_btn2.setVisible(true);
	}
	public void withdrawalEjectExited(MouseEvent event) {
		withdrawal_eject_btn2.setVisible(false);
		withdrawal_eject_btn.setVisible(true);
	}

	public void withdrawalBackEntered(MouseEvent event) {
		withdrawal_back_btn.setVisible(false);
		withdrawal_back_btn2.setVisible(true);
	}
	public void withdrawalBackExited(MouseEvent event) {
		withdrawal_back_btn2.setVisible(false);
		withdrawal_back_btn.setVisible(true);
	}
	public void confirmWithdrawalEntered(MouseEvent event) {
		confirm_withdrawal_btn.setVisible(false);
		confirm_withdrawal_btn2.setVisible(true);
	}
	public void confirmWithdrawalExited(MouseEvent event) {
		confirm_withdrawal_btn2.setVisible(false);
		confirm_withdrawal_btn.setVisible(true);
	}
	public void withdraw(MouseEvent event) {
		String amountText=withdrawal_amount.getText();
		if(isInteger(amountText)) {
			int amount = Integer.parseInt(amountText);
			int currentBalance=cardReader.getBalance();
			if(amount<=0) {
				showErrorDialog("Invalid Amount", "The amount must be positive.");
				withdrawal_amount.setText("");
			}
			else if(currentBalance>=amount) {
				cardReader.withdraw(amount);
				showInfoDialog("Transaction Successful", "Your withdrawal has been completed successfully.");
				withdrawal_amount.setText("");
			}
			else {
				showErrorDialog("Insufficient Funds", "You cannot withdraw more than your account balance. Please enter a smaller amount.");
				withdrawal_amount.setText("");
			}
		}
		else {
			withdrawal_amount.setText("");
			showErrorDialog("Invalid Amount", "Please check the entered amount and try again.");
		}
	}
	public void withdrawalToMenu(MouseEvent event) {
		withdrawal_amount.setText("");
		withdrawal.setVisible(false);
		menu.setVisible(true);
	}

	// ---------- Summary screen ----------
	@FXML
	private ImageView print_btn;
	@FXML
	private ImageView print_btn2;
	@FXML
	private ImageView summary_back_btn;
	@FXML
	private ImageView summary_back_btn2;
	@FXML
	private ImageView summary_eject_btn2;
	@FXML
	private ImageView summary_eject_btn;
	public void summaryEjectEntered(MouseEvent event) {
		summary_eject_btn.setVisible(false);
		summary_eject_btn2.setVisible(true);
	}
	public void summaryEjectExited(MouseEvent event) {
		summary_eject_btn2.setVisible(false);
		summary_eject_btn.setVisible(true);
	}
	public void summaryToWelcome(MouseEvent event) {
		summary.setVisible(false);
		welcome.setVisible(true);
	}
	public void summaryBackEntered(MouseEvent event) {
		summary_back_btn.setVisible(false);
		summary_back_btn2.setVisible(true);
	}
	public void summaryBackExited(MouseEvent event) {
		summary_back_btn2.setVisible(false);
		summary_back_btn.setVisible(true);
	}
	public void summaryToMenu(MouseEvent event) {
		summary.setVisible(false);
		menu.setVisible(true);
	}
	public void printEntered(MouseEvent event) {
		print_btn.setVisible(false);
		print_btn2.setVisible(true);
	}
	public void printExited(MouseEvent event) {
		print_btn2.setVisible(false);
		print_btn.setVisible(true);
	}
	public void printSummary(MouseEvent event) {
		CardReader.Transaction[] history=cardReader.getHistory();
		try {
			new PdfTransaction().write(history);
			showInfoDialog("PDF Created Successfully", "The PDF containing the transactions has been created successfully.");
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	// ---------- Helpers ----------
	private boolean isInteger(String input) {
        if (input == null || input.isEmpty()) {
            return false;
        }
        try {
            Integer.parseInt(input);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
	private void showErrorDialog(String header, String content) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
	private void showInfoDialog(String header, String content) {

	    Alert alert = new Alert(AlertType.INFORMATION);
	    alert.setTitle("Information");
	    alert.setHeaderText(header);
	    alert.setContentText(content);
	    alert.showAndWait();
	}
}
