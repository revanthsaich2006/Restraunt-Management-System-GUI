package util;

import java.io.FileOutputStream;
import java.time.format.DateTimeFormatter;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import model.Order;
import model.OrderItem;

public class BillGenerator {

    /**
     * Transforms an Order object into a formatted PDF file.
     * Returns the filename if successful, so the app can open or print it.
     */
    public static String generateBillPDF(Order order) {

        String fileName = "bill_" + order.getOrderId() + ".pdf";

        try {
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(fileName));
            document.open();

            // Set up our typography styles for a clean, readable look
            Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD);
            Font normalFont = new Font(Font.HELVETICA, 12);

            // Add the Header info
            Paragraph title = new Paragraph("Restaurant Bill\n\n", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            document.add(new Paragraph("Order ID: " + order.getOrderId(), normalFont));
            document.add(new Paragraph("Table No: " + order.getTable().getTableNumber(), normalFont));
            document.add(new Paragraph("Waiter: " + order.getWaiter().getUsername(), normalFont));
            document.add(new Paragraph(
                    "Date: " + order.getOrderTime()
                            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                    normalFont));

            document.add(new Paragraph("\n"));

            // Create a 3-column table for the food items, quantities, and prices
            PdfPTable table = new PdfPTable(3);
            table.setWidthPercentage(100);
            table.addCell("Item");
            table.addCell("Quantity");
            table.addCell("Price");

            // Loop through the order and fill the table rows
            for (OrderItem oi : order.getItems()) {
                table.addCell(oi.getItem().getName());
                table.addCell(String.valueOf(oi.getQuantity()));
                table.addCell("₩" + oi.getSubtotal());
            }

            document.add(table);
            document.add(new Paragraph("\n"));

            // Final breakdown including the extra fees defined in the Order model
            document.add(new Paragraph("Subtotal: ₩" + order.getSubtotal(), normalFont));
            document.add(new Paragraph("Service Charge (5%): ₩" + order.getServiceCharge(), normalFont));
            document.add(new Paragraph("Tax (3%): ₩" + order.getTax(), normalFont));
            document.add(new Paragraph("----------------------------------"));
            document.add(new Paragraph("Grand Total: ₩" + order.getGrandTotal(), titleFont));

            document.close();
            return fileName;

        } catch (Exception e) {
            // Log the error to the console if the PDF fails to write
            e.printStackTrace();
            return null;
        }
    }
}