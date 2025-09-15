package vn.iotstar.service;

import vn.iotstar.entity.User;
import vn.iotstar.entity.Video;

import java.util.List;
import java.util.Optional;

public interface VideoService {
    List<Video> findAll();
    List<Video> search(String keyword);
    List<Video> findByUserId(Integer userId);
    Optional<Video> findById(Integer id);
    Video create(User owner, Integer cateId, String title, String description, String poster, String source, Boolean active);
    Video update(Integer id, Integer cateId, String title, String description, String poster, String source, Boolean active);
    boolean delete(Integer id);
}