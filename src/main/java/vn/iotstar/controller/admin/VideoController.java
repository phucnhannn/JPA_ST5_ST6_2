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
import vn.iotstar.entity.Video;
import vn.iotstar.entity.Category;
import vn.iotstar.service.VideoService;
import vn.iotstar.service.CategoryService;
import vn.iotstar.service.Impl.VideoServiceImpl;
import vn.iotstar.service.Impl.CategoryServiceImpl;
import vn.iotstar.utils.UploadUtils;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@WebServlet(urlPatterns = {
        "/admin/video",
        "/admin/video/edit",
        "/admin/video/update",
        "/admin/video/delete"
})
@MultipartConfig
public class VideoController extends HttpServlet {

    private transient VideoService videoService;
    private transient CategoryService categoryService;

    @Override
    public void init() {
        videoService = new VideoServiceImpl();
        categoryService = new CategoryServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        switch (path) {
            case "/admin/video" -> showList(req, resp);
            case "/admin/video/edit" -> showEdit(req, resp);
            case "/admin/video/delete" -> delete(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String q = req.getParameter("q");
        List<Video> items = (q == null || q.isBlank()) ? videoService.findAll() : videoService.search(q);
        List<Category> cates = categoryService.findAll();
        HttpSession session = req.getSession(false);
        User current = (session != null) ? (User) session.getAttribute("currentUser") : null;
        req.setAttribute("currentUser", current);
        req.setAttribute("videos", items);
        req.setAttribute("categories", cates);
        req.getRequestDispatcher("/views/admin/videos.jsp").forward(req, resp);
    }

    private void showEdit(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idStr = req.getParameter("id");
        if (idStr != null) {
            try {
                Integer id = Integer.valueOf(idStr);
                Optional<Video> v = videoService.findById(id);
                HttpSession session = req.getSession(false);
                User current = (session != null) ? (User) session.getAttribute("currentUser") : null;
                if (v.isPresent() && current != null && v.get().getOwner() != null &&
                        current.getUserId().equals(v.get().getOwner().getUserId())) {
                    req.setAttribute("video", v.get());
                }
            } catch (NumberFormatException ignored) { }
        }
        showList(req, resp);
    }

    private void delete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String idStr = req.getParameter("id");
        if (idStr != null) {
            try {
                Integer id = Integer.valueOf(idStr);
                Optional<Video> v = videoService.findById(id);
                HttpSession session = req.getSession(false);
                User current = (session != null) ? (User) session.getAttribute("currentUser") : null;
                if (v.isPresent() && current != null && v.get().getOwner() != null &&
                        current.getUserId().equals(v.get().getOwner().getUserId())) {
                    videoService.delete(id);
                }
            } catch (NumberFormatException ignored) { }
        }
        resp.sendRedirect(req.getContextPath() + "/admin/video");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String path = req.getServletPath();
        if ("/admin/video/update".equals(path)) {
            update(req, resp);
            return;
        }
        resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
    }

    private void update(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");
        Integer id = Integer.valueOf(req.getParameter("id"));
        String title = req.getParameter("title");
        String description = req.getParameter("description");
        String posterText = req.getParameter("poster");
        String sourceText = req.getParameter("source");
        String cateIdStr = req.getParameter("cateId");
        Integer cateId = null;
        if (cateIdStr != null && !cateIdStr.isBlank()) {
            try { cateId = Integer.valueOf(cateIdStr); } catch (NumberFormatException ignored) {}
        }
        // Form không còn checkbox 'active' => để null để giữ nguyên
        Boolean active = null;

        Part posterPart = null;
        try { posterPart = req.getPart("posterFile"); } catch (Exception ignored) {}
        Part sourcePart = null;
        try { sourcePart = req.getPart("sourceFile"); } catch (Exception ignored) {}

        Optional<Video> v = videoService.findById(id);
        HttpSession session = req.getSession(false);
        User current = (session != null) ? (User) session.getAttribute("currentUser") : null;
        if (v.isPresent() && current != null && v.get().getOwner() != null &&
                current.getUserId().equals(v.get().getOwner().getUserId())) {
            String uploadedPoster = null;
            if (posterPart != null && posterPart.getSize() > 0) {
                uploadedPoster = UploadUtils.saveToUploads(req, posterPart);
            }
            String finalPoster = (uploadedPoster != null) ? uploadedPoster :
                    ((posterText != null && !posterText.isBlank()) ? posterText : v.get().getPoster());

            String uploadedSource = null;
            if (sourcePart != null && sourcePart.getSize() > 0) {
                uploadedSource = UploadUtils.saveToUploads(req, sourcePart);
            }
            String finalSource = (uploadedSource != null) ? uploadedSource :
                    ((sourceText != null && !sourceText.isBlank()) ? sourceText : v.get().getSource());

            videoService.update(id, cateId, title, description, finalPoster, finalSource, active);
        }
        resp.sendRedirect(req.getContextPath() + "/admin/video");
    }
}