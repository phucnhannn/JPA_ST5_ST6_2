package vn.iotstar.dao;

import vn.iotstar.entity.Video;

import java.util.List;
import java.util.Optional;

public interface VideoDao {
    Video create(Video entity);
    Video update(Video entity);
    boolean remove(Integer id);
    Optional<Video> findById(Integer id);
    List<Video> findAll();
    List<Video> search(String keyword);
    List<Video> findByCategoryId(Integer cateId);
    List<Video> findByUserId(Integer userId);
}
