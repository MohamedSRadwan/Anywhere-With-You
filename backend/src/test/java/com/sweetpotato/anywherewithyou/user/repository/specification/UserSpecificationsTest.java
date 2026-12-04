package com.sweetpotato.anywherewithyou.user.repository.specification;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import com.sweetpotato.anywherewithyou.user.model.User;
import com.sweetpotato.anywherewithyou.user.model.UserRole;
import com.sweetpotato.anywherewithyou.user.model.UserStatus;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

class UserSpecificationsTest {

    @SuppressWarnings("unchecked")
    private final Root<User> root = mock(Root.class);
    @SuppressWarnings("unchecked")
    private final CriteriaQuery<User> cq = mock(CriteriaQuery.class);
    private final CriteriaBuilder cb = mock(CriteriaBuilder.class);

    @Test
    void nullFiltersReturnNullPredicateInsteadOfNullSpecification() {
        assertNull(UserSpecifications.hasRole(null).toPredicate(root, cq, cb));
        assertNull(UserSpecifications.hasStatus(null).toPredicate(root, cq, cb));
        assertNull(UserSpecifications.matchesQuery(null).toPredicate(root, cq, cb));
        assertNull(UserSpecifications.matchesQuery("   ").toPredicate(root, cq, cb));
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void hasRoleAndHasStatusBuildEqualityPredicates() {
        Path rolePath = mock(Path.class);
        Path statusPath = mock(Path.class);
        Predicate p1 = mock(Predicate.class);
        Predicate p2 = mock(Predicate.class);

        when(root.get("role")).thenReturn(rolePath);
        when(root.get("status")).thenReturn(statusPath);
        when(cb.equal(rolePath, UserRole.ADMIN)).thenReturn(p1);
        when(cb.equal(statusPath, UserStatus.ACTIVATED)).thenReturn(p2);

        UserSpecifications.hasRole(UserRole.ADMIN).toPredicate(root, cq, cb);
        UserSpecifications.hasStatus(UserStatus.ACTIVATED).toPredicate(root, cq, cb);

        verify(cb).equal(rolePath, UserRole.ADMIN);
        verify(cb).equal(statusPath, UserStatus.ACTIVATED);
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void matchesQueryEscapesLikeWildcardsAndUsesOrForNonEmail() {
        Path namePath = mock(Path.class);
        Path emailPath = mock(Path.class);
        Expression lowerName = mock(Expression.class);
        Expression lowerEmail = mock(Expression.class);
        Predicate likeName = mock(Predicate.class);
        Predicate likeEmail = mock(Predicate.class);

        when(root.get("name")).thenReturn(namePath);
        when(root.get("email")).thenReturn(emailPath);
        when(cb.lower(namePath)).thenReturn(lowerName);
        when(cb.lower(emailPath)).thenReturn(lowerEmail);
        when(cb.like(any(Expression.class), any(String.class), eq('!')))
                .thenReturn(likeName, likeEmail);

        Specification<User> spec = UserSpecifications.matchesQuery("  Al_ice% ! ");
        spec.toPredicate(root, cq, cb);

        verify(cb).like(lowerName, "%al!_ice!% !!%", '!');
        verify(cb).like(lowerEmail, "%al!_ice!% !!%", '!');
        verify(cb).or(likeName, likeEmail);
    }
}
