package com.example.demo.model.repositories.impl;

import com.example.demo.dto.Pagination;
import com.example.demo.model.Mails;
import com.example.demo.model.repositories.MailsRepoCustom;
import com.example.demo.utils.constants.Constants;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MailsRepoCustomImpl implements MailsRepoCustom {

    @PersistenceContext
    private EntityManager entityManager;

    private static int PAGE_SIZE = 10;

    @Override
    public Object[] getAllMails(Map<String, String> params) throws NumberFormatException {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Mails> criteriaQuery = criteriaBuilder.createQuery(Mails.class);
        Root<Mails> root = criteriaQuery.from(Mails.class);
        criteriaQuery.select(root);

        List<Predicate> predicates = new ArrayList<>();

        if (params.containsKey(Constants.SENDER)) {
            Path<String> path = root.get(Constants.SENDER);
            predicates.add(criteriaBuilder.like(path, "%" + params.get(Constants.SENDER) + "%"));
        }
        if (params.containsKey(Constants.RECIPIENT)) {
            Path<String> path = root.get(Constants.RECIPIENT);
            predicates.add(criteriaBuilder.equal(path, params.get(Constants.RECIPIENT)));
        }


        criteriaQuery.where(criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]))).orderBy(criteriaBuilder.asc(root.get(Constants.SENTAT)));


        if (params.containsKey(Constants.PAGE)) {
            long totalCount = entityManager.createQuery(criteriaQuery).getResultList().size();
            return this.pagination(params, criteriaQuery, totalCount);
        }

        return new Object[]{entityManager.createQuery(criteriaQuery).getResultList(), new Pagination()};

    }

    private Object[] pagination(Map<String, String> params, CriteriaQuery<Mails> criteriaQuery, long totalCount) {
        int pageSize = params.containsKey(Constants.PAGESIZE) ? Integer.parseInt(params.get(Constants.PAGESIZE)) : PAGE_SIZE;

        TypedQuery<Mails> typedQuery = entityManager.createQuery(criteriaQuery);
        typedQuery.setFirstResult((Integer.parseInt(params.get(Constants.PAGE)) - 1) * pageSize);
        typedQuery.setMaxResults(pageSize);
        List<Mails> ls = typedQuery.getResultList();


        Pagination pagination = Pagination.builder()
                .page(Long.parseLong(params.get(Constants.PAGE)))
                .pageSize(ls.size())
                .totalPages((totalCount / pageSize) + 1)
                .totalCount(totalCount)
                .build();

        return new Object[]{ls, pagination};

    }


}
