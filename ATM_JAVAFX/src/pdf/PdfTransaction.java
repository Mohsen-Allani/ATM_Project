package pdf;

import java.io.IOException;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;

import packageLecteur.Lecteur;

//ecrit l'historique des transactions dans transactions.pdf
public class PdfTransaction {
	private static final String FICHIER = "transactions.pdf";

	public void transaction(Lecteur.Transaction[] historique) throws IOException {
		try (Document document = new Document(new PdfDocument(new PdfWriter(FICHIER)))) {
			document.add(new Paragraph("Transaction summary").setFontSize(18));
			Table table = new Table(UnitValue.createPercentArray(3)).useAllAvailableWidth();
			table.addHeaderCell("ID");
			table.addHeaderCell("Transaction");
			table.addHeaderCell("Amount (DT)");
			for (Lecteur.Transaction t : historique) {
				if (t != null) {
					table.addCell(String.valueOf(t.getid()));
					table.addCell(t.getType());
					table.addCell(String.valueOf(t.getmontant()));
				}
			}
			document.add(table);
		}
	}
}
