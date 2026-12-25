package pdf;

import java.io.IOException;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;

import cardreader.CardReader;

/** Writes the transaction history to transactions.pdf. */
public class PdfTransaction {
	private static final String FILE_NAME = "transactions.pdf";

	public void write(CardReader.Transaction[] history) throws IOException {
		try (Document document = new Document(new PdfDocument(new PdfWriter(FILE_NAME)))) {
			document.add(new Paragraph("Transaction summary").setFontSize(18));
			Table table = new Table(UnitValue.createPercentArray(3)).useAllAvailableWidth();
			table.addHeaderCell("ID");
			table.addHeaderCell("Transaction");
			table.addHeaderCell("Amount (DT)");
			for (CardReader.Transaction t : history) {
				if (t != null) {
					table.addCell(String.valueOf(t.getId()));
					table.addCell(t.getType());
					table.addCell(String.valueOf(t.getAmount()));
				}
			}
			document.add(table);
		}
	}
}
