package servlet;

import dao.ProductDAO;
import model.Product;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@WebServlet("/api/prodotti")
public class ProductXmlServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // Abilita CORS per permettere le chiamate dal frontend su porta 8080
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setContentType("application/xml;charset=UTF-8");

        String idParam = req.getParameter("id");
        String categoryParam = req.getParameter("categoria");

        try (PrintWriter out = resp.getWriter()) {
            out.println("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");

            if (idParam != null && !idParam.isBlank()) {
                // Caso 1: Richiesta singolo prodotto da Spring Boot (?id=101)
                Optional<Product> opt = productDAO.findById(Long.parseLong(idParam));
                if (opt.isEmpty()) {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.println("<errore>Prodotto non trovato</errore>");
                    return;
                }
                out.println("<prodotti>");
                writeProductXml(out, opt.get());
                out.println("</prodotti>");
            } else {
                // Caso 2: Richiesta catalogo per categoria dal Browser (?categoria=elettronica)
                String category = (categoryParam != null && !categoryParam.isBlank()) ? categoryParam : "elettronica";
                List<Product> products = productDAO.findByCategoryRandom5(category);

                out.println("<prodotti categoria=\"" + escapeXml(category) + "\">");
                for (Product p : products) {
                    writeProductXml(out, p);
                }
                out.println("</prodotti>");
            }
        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private void writeProductXml(PrintWriter out, Product p) {
        out.println("  <prodotto>");
        out.println("    <id>" + p.getId() + "</id>");
        out.println("    <nome>" + escapeXml(p.getName()) + "</nome>");
        out.println("    <descrizione>" + escapeXml(p.getDescription()) + "</descrizione>");
        out.println("    <prezzo>" + p.getPrice() + "</prezzo>");
        out.println("    <marca>" + escapeXml(p.getBrand()) + "</marca>");
        out.println("    <immagine>" + escapeXml(p.getImage()) + "</immagine>");
        out.println("    <disponibilita>" + escapeXml(p.getAvailability()) + "</disponibilita>");
        out.println("  </prodotto>");
    }

    private String escapeXml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
