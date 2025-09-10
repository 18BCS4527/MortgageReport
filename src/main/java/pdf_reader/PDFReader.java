package pdf_reader;

import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import com.itextpdf.html2pdf.ConverterProperties;
import com.itextpdf.html2pdf.HtmlConverter;
import com.itextpdf.kernel.events.PdfDocumentEvent;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import java.io.FileInputStream;


public class PDFReader {
	public static void main(String[] args) {
		String filePath = "/Users/dineshreddychilakam/Downloads/Mortgage/Mortgage.dat";
		String outputHtml = "/Users/dineshreddychilakam/Downloads/Mortgage/report.html";
		String outputPdf = "/Users/dineshreddychilakam/Downloads/Mortgage/report.pdf";

		List<Transactions> transactionList = new ArrayList<Transactions>();
		try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
			String line;
			while ((line = br.readLine()) != null) {
				String[] parts = line.trim().split("\\s+");

				if (parts.length == 6) {
					int id = Integer.parseInt(parts[0]);
					int paymentNumber = Integer.parseInt(parts[1]);
					int interest = Integer.parseInt(parts[2]);
					int principal = Integer.parseInt(parts[3]);
					int totalEmi = Integer.parseInt(parts[4]);
					int outstandingPrincipal = Integer.parseInt(parts[5]);

					if (id < 2) {
						Transactions transaction = new Transactions();
						transaction.setPaymentNumber(paymentNumber);
						transaction.setInterest(interest);
						transaction.setPrincipal(principal);
						transaction.setTotalEmi(totalEmi);
						transaction.setOutstandingPrincipal(outstandingPrincipal);
						transactionList.add(transaction);
					}
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}

		// Generate HTML report
		try {
			generateHtmlReport(transactionList, outputHtml);
			System.out.println("HTML report generated at: " + outputHtml);
		} catch (IOException e) {
			e.printStackTrace();
		}
		
        // Convert HTML to PDF
        try  {
            // Create writer and PdfDocument
            PdfWriter writer = new PdfWriter(new FileOutputStream(outputPdf));
            PdfDocument pdfDoc = new PdfDocument(writer);

            // Attach footer handler
            pdfDoc.addEventHandler(PdfDocumentEvent.END_PAGE, new FooterHandler());

            // Convert HTML to PDF with converter properties
            ConverterProperties props = new ConverterProperties();
            HtmlConverter.convertToPdf(new FileInputStream(outputHtml), pdfDoc, props);

            pdfDoc.close();
            System.out.println("PDF created with footer at: " + outputPdf);
        } catch (Exception e) {
            e.printStackTrace();
        }
	}

	private static void generateHtmlReport(List<Transactions> txns, String outPath) throws IOException {
		StringBuilder html = new StringBuilder();

		html.append("<!doctype html>\n<html lang=\"en\">\n<head>\n<meta charset=\"utf-8\">\n");
		html.append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\n");
		html.append("<title>Mortgage Report</title>\n");

		// CSS
		html.append("<style>\n");
		html.append("  body { font-family: Arial, sans-serif; padding: 20px; }\n");
		html.append("  table { border-collapse: collapse; width: 100%; max-width: 1100px; margin-bottom: 20px; }\n");
		html.append("  th, td { padding: 10px 12px; border: 1px solid #e0e0e0; }\n");
		html.append("  th { background: #2f6f8f; color: white; text-align: left; }\n");
		html.append("  tr:nth-child(even) { background: #f7f7f7; }\n");
		html.append("  tr:nth-child(odd) { background: white; }\n");
		html.append("  td.num { text-align: right; font-variant-numeric: tabular-nums; }\n");
		html.append("  #pagination { margin-top: 10px; display: flex; align-items: center; gap: 10px; }\n");
		html.append(
				"  button { padding: 6px 12px; border: 1px solid #2f6f8f; background: #2f6f8f; color: white; cursor: pointer; border-radius: 4px; }\n");
		html.append("  button:disabled { background: #ccc; border-color: #ccc; cursor: not-allowed; }\n");
		html.append("</style>\n</head>\n<body>\n");

		html.append("<h2>Mortgage Payment Schedule</h2>\n");

		html.append("<table id=\"txnTable\">\n");
		html.append("<thead>\n<tr>\n");
		html.append("  <th>Payment Number</th>\n");
		html.append("  <th class=\"num\">Interest</th>\n");
		html.append("  <th class=\"num\">Principal</th>\n");
		html.append("  <th class=\"num\">Total EMI</th>\n");
		html.append("  <th class=\"num\">Outstanding Principal</th>\n");
		html.append("</tr>\n</thead>\n<tbody>\n");

		int rowNo = 1;
		for (Transactions t : txns) {
			html.append("<tr>\n");
			html.append("  <td>").append(escapeHtml(String.valueOf(t.getPaymentNumber()))).append("</td>\n");
			html.append("  <td class=\"num\">$").append(escapeHtml(String.valueOf(t.getInterest()))).append("</td>\n");
			html.append("  <td class=\"num\">$").append(escapeHtml(String.valueOf(t.getPrincipal()))).append("</td>\n");
			html.append("  <td class=\"num\">$").append(escapeHtml(String.valueOf(t.getTotalEmi()))).append("</td>\n");
			html.append("  <td class=\"num\"><b>$").append(escapeHtml(String.valueOf(t.getOutstandingPrincipal())))
					.append("</b></td>\n");
			html.append("</tr>\n");
		}

		html.append("</tbody>\n</table>\n");

		// Pagination controls
		html.append("<div id=\"pagination\">\n");
		html.append("  <button id=\"prevBtn\">Previous</button>\n");
		html.append("  <span id=\"pageInfo\"></span>\n");
		html.append("  <button id=\"nextBtn\">Next</button>\n");
		html.append("</div>\n");

		// JavaScript for pagination
		html.append("<script>\n");
		html.append("const rowsPerPage = 30;\n");
		html.append("let currentPage = 1;\n");
		html.append("const table = document.getElementById('txnTable');\n");
		html.append("const tbody = table.getElementsByTagName('tbody')[0];\n");
		html.append("const rows = tbody.getElementsByTagName('tr');\n");
		html.append("const totalPages = Math.ceil(rows.length / rowsPerPage);\n");
		html.append("const pageInfo = document.getElementById('pageInfo');\n");
		html.append("const prevBtn = document.getElementById('prevBtn');\n");
		html.append("const nextBtn = document.getElementById('nextBtn');\n");
		html.append("\n");
		html.append("function showPage(page) {\n");
		html.append("  currentPage = page;\n");
		html.append("  const start = (page - 1) * rowsPerPage;\n");
		html.append("  const end = start + rowsPerPage;\n");
		html.append("  for (let i = 0; i < rows.length; i++) {\n");
		html.append("    rows[i].style.display = (i >= start && i < end) ? '' : 'none';\n");
		html.append("  }\n");
		html.append("  pageInfo.textContent = 'Page ' + currentPage + ' of ' + totalPages;\n");
		html.append("  prevBtn.disabled = (currentPage === 1);\n");
		html.append("  nextBtn.disabled = (currentPage === totalPages);\n");
		html.append("}\n");
		html.append("\n");
		html.append("prevBtn.addEventListener('click', () => { if (currentPage > 1) showPage(currentPage - 1); });\n");
		html.append(
				"nextBtn.addEventListener('click', () => { if (currentPage < totalPages) showPage(currentPage + 1); });\n");
		html.append("\n");
		html.append("showPage(1);\n");
		html.append("</script>\n");

		html.append("</body>\n</html>");

		Files.write(Paths.get(outPath), html.toString().getBytes());
	}

	private static String escapeHtml(String s) {
		if (s == null)
			return "";
		return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'",
				"&#39;");
	}

}
