package vn.iotstar.controller.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import vn.iotstar.entity.User;
import vn.iotstar.service.VideoService;
import vn.iotstar.service.Impl.VideoServiceImpl;
import vn.iotstar.utils.UploadUtils;

import java.io.IOException;

@WebServlet(urlPatterns = "/admin/video/create")
@MultipartConfig
public class AddVideoController extends HttpServlet {

    private transient VideoService service;

    @Override
    public void init() {
        service = new VideoServiceImpl();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String title = req.getParameter("title");
        String description = req.getParameter("description");
        String poster = req.getParameter("poster");
        String source = req.getParameter("source");
        String cateIdStr = req.getParameter("cateId");
        Integer cateId = null;
        if (cateIdStr != null && !cateIdStr.isBlank()) {
            try { cateId = Integer.valueOf(cateIdStr); } catch (NumberFormatException ignored) {}
        }
        // Checkbox 'active' đã bị loại bỏ => truyền null để service tự đặt mặc định
        Boolean active = null;

        Part posterPart = null;
        try { posterPart = req.getPart("posterFile"); } catch (Exception ignored) {}
        String uploadedPoster = null;
        if (posterPart != null && posterPart.getSize() > 0) {
            uploadedPoster = UploadUtils.saveToUploads(req, posterPart);
        }
        String finalPoster = (uploadedPoster != null) ? uploadedPoster : poster;

        Part sourcePart = null;
        try { sourcePart = req.getPart("sourceFile"); } catch (Exception ignored) {}
        String uploadedSource = null;
        if (sourcePart != null && sourcePart.getSize() > 0) {
            uploadedSource = UploadUtils.saveToUploads(req, sourcePart);
        }
        String finalSource = (uploadedSource != null) ? uploadedSource : source;

        HttpSession session = req.getSession(false);
        User current = (session != null) ? (User) session.getAttribute("currentUser") : null;
        if (current != null) {
            service.create(current, cateId, title, description, finalPoster, finalSource, active);
        }
        resp.sendRedirect(req.getContextPath() + "/admin/video");
    }
}