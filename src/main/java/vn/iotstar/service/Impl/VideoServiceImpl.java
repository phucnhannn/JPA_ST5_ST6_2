package vn.iotstar.service.Impl;

import vn.iotstar.dao.CategoryDao;
import vn.iotstar.dao.Impl.CategoryImpl;
import vn.iotstar.dao.Impl.VideoDaoImpl;
import vn.iotstar.dao.VideoDao;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.User;
import vn.iotstar.entity.Video;
import vn.iotstar.service.VideoService;

import java.util.List;
import java.util.Optional;

public class VideoServiceImpl implements VideoService {

    private final VideoDao videoDao = new VideoDaoImpl();
    private final CategoryDao categoryDao = new CategoryImpl();

    @Override
    public List<Video> findAll() {
        return videoDao.findAll();
    }

    @Override
    public List<Video> search(String keyword) {
        return videoDao.search(keyword);
    }

    @Override
    public List<Video> findByUserId(Integer userId) {
        return videoDao.findByUserId(userId);
    }

    @Override
    public Optional<Video> findById(Integer id) {
        return videoDao.findById(id);
    }

    @Override
    public Video create(User owner, Integer cateId, String title, String description, String poster, String source, Boolean active) {
        Video v = new Video();
        v.setOwner(owner);
        v.setTitle(title);
        v.setDescription(description);
        v.setPoster(poster);
        v.setSource(source);
        v.setActive(active != null ? active : Boolean.TRUE);
        if (cateId != null) {
            categoryDao.findById(cateId).ifPresent(v::setCategory);
        }
        return videoDao.create(v);
    }

    @Override
    public Video update(Integer id, Integer cateId, String title, String description, String poster, String source, Boolean active) {
        Video v = videoDao.findById(id).orElseThrow(() -> new IllegalArgumentException("Video not found: " + id));
        if (title != null) v.setTitle(title);
        if (description != null) v.setDescription(description);
        if (poster != null) v.setPoster(poster);
        if (source != null) v.setSource(source);
        if (active != null) v.setActive(active);
        if (cateId != null) {
            Category cate = categoryDao.findById(cateId).orElse(null);
            v.setCategory(cate);
        }
        return videoDao.update(v);
    }

    @Override
    public boolean delete(Integer id) {
        return videoDao.remove(id);
    }
}