package vn.iotstar.dao.Impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import vn.iotstar.configs.JPAConfig;
import vn.iotstar.dao.VideoDao;
import vn.iotstar.entity.Video;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class VideoDaoImpl implements VideoDao {
    @Override
    public Video create(Video entity) {
        EntityManager em = JPAConfig.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(entity);
            tx.commit();
            return entity;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public Video update(Video entity) {
        EntityManager em = JPAConfig.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Video merged = em.merge(entity);
            tx.commit();
            return merged;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean remove(Integer id) {
        EntityManager em = JPAConfig.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            Video v = em.find(Video.class, id);
            if (v == null) return false;
            tx.begin();
            em.remove(v);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Video> findById(Integer id) {
        EntityManager em = JPAConfig.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Video.class, id));
        } finally {
            em.close();
        }
    }

    @Override
    public List<Video> findAll() {
        EntityManager em = JPAConfig.getEntityManager();
        try {
            TypedQuery<Video> q = em.createQuery(
                "SELECT v FROM Video v LEFT JOIN FETCH v.category LEFT JOIN FETCH v.owner ORDER BY v.videoId DESC",
                Video.class);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Video> search(String keyword) {
        if (keyword == null || keyword.isBlank()) return findAll();
        EntityManager em = JPAConfig.getEntityManager();
        try {
            TypedQuery<Video> q = em.createQuery(
                "SELECT v FROM Video v LEFT JOIN FETCH v.category LEFT JOIN FETCH v.owner " +
                "WHERE LOWER(v.title) LIKE :kw OR LOWER(v.description) LIKE :kw ORDER BY v.videoId DESC",
                Video.class);
            q.setParameter("kw", "%" + keyword.toLowerCase() + "%");
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Video> findByCategoryId(Integer cateId) {
        if (cateId == null) return Collections.emptyList();
        EntityManager em = JPAConfig.getEntityManager();
        try {
            TypedQuery<Video> q = em.createQuery(
                "SELECT v FROM Video v LEFT JOIN FETCH v.category LEFT JOIN FETCH v.owner WHERE v.category.cateid = :cid ORDER BY v.videoId DESC",
                Video.class);
            q.setParameter("cid", cateId);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Video> findByUserId(Integer userId) {
        if (userId == null) return Collections.emptyList();
        EntityManager em = JPAConfig.getEntityManager();
        try {
            TypedQuery<Video> q = em.createQuery(
                "SELECT v FROM Video v LEFT JOIN FETCH v.category LEFT JOIN FETCH v.owner WHERE v.owner.userId = :uid ORDER BY v.videoId DESC",
                Video.class);
            q.setParameter("uid", userId);
            return q.getResultList();
        } finally {
            em.close();
        }
    }
}
