package servlet;

import dao.ProductDAO;
import model.Product;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();

    private boolean isAuthenticated(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && Boolean.TRUE.equals(session.getAttribute("loggedIn"));
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!isAuthenticated(req)) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        String action = req.getParameter("action");
        try {
            if ("edit".equals(action)) {
                Long id = Long.parseLong(req.getParameter("id"));
                Product p = productDAO.findById(id).orElseThrow();
                req.setAttribute("product", p);
                req.getRequestDispatcher("/WEB-INF/views/edit.jsp").forward(req, resp);
            } else {
                req.setAttribute("products", productDAO.findAll());
                req.getRequestDispatcher("/WEB-INF/views/admin.jsp").forward(req, resp);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!isAuthenticated(req)) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        String action = req.getParameter("action");
        try {
            if ("delete".equals(action)) {
                productDAO.delete(Long.parseLong(req.getParameter("id")));
            } else if ("create".equals(action) || "update".equals(action)) {
                Product p = new Product(
                        "update".equals(action) ? Long.parseLong(req.getParameter("id")) : null,
                        req.getParameter("category"),
                        req.getParameter("name"),
                        req.getParameter("description"),
                        Double.parseDouble(req.getParameter("price")),
                        req.getParameter("brand"),
                        req.getParameter("image"),
                        req.getParameter("availability"),
                        Integer.parseInt(req.getParameter("stockQuantity"))
                );
                if ("create".equals(action)) {
                    productDAO.insert(p);
                } else {
                    productDAO.update(p);
                }
            }
            resp.sendRedirect(req.getContextPath() + "/admin");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}