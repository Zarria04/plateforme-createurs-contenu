package ma.emsi.creatorplatform.dao;

import jakarta.persistence.EntityManager;
import ma.emsi.creatorplatform.model.Comment;
import ma.emsi.creatorplatform.model.Content;

import java.util.List;

public class CommentDao extends GenericDao<Comment> {

    public CommentDao(EntityManager em) {
        super(em, Comment.class);
    }

    public List<Comment> findByContent(Content content) {
        return em.createQuery("SELECT c FROM Comment c WHERE c.content = :ct ORDER BY c.createdAt ASC", Comment.class)
                .setParameter("ct", content).getResultList();
    }

    public int deleteByContent(Content content) {
        return em.createQuery("DELETE FROM Comment c WHERE c.content = :ct").setParameter("ct", content).executeUpdate();
    }
}
