package com.hotelArtichaut.back.adapter.out.persistence;

import com.hotelArtichaut.back.adapter.out.persistence.entity.ClientJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.entity.UserJpaEntity;
import com.hotelArtichaut.back.adapter.out.persistence.repository.client.ClientSpringDataRepository;
import com.hotelArtichaut.back.adapter.out.persistence.repository.review.ReviewJpaRepository;
import com.hotelArtichaut.back.domain.model.PublicReview;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ReviewJpaAdapter implements ReviewJpaRepository {

    private final ClientSpringDataRepository clientSpringDataRepository;

    @Override
    public List<PublicReview> findPublished(int limit) {
        int safeLimit = Math.max(1, limit);
        return clientSpringDataRepository
                .findByIsReviewPublishedClientTrueOrderByReviewCreatedAtClientDesc(PageRequest.of(0, safeLimit))
                .stream()
                .map(this::toPublicReview)
                .toList();
    }

    private PublicReview toPublicReview(ClientJpaEntity entity) {
        UserJpaEntity user = entity.getUser();
        String firstName = user != null ? user.getSurnameUser() : "";
        String lastName = user != null ? user.getNameUser() : "";
        String displayName = buildDisplayName(firstName, lastName);

        return new PublicReview(
                entity.getIdClient(),
                entity.getReviewTitleClient(),
                entity.getReviewTextClient(),
                entity.getReviewNoteClient(),
                entity.getReviewCreatedAtClient(),
                displayName
        );
    }

    private String buildDisplayName(String firstName, String lastName) {
        String fn = firstName == null ? "" : firstName.trim();
        String ln = lastName == null ? "" : lastName.trim();
        if (fn.isEmpty() && ln.isEmpty()) {
            return "";
        }
        if (ln.isEmpty()) {
            return fn;
        }
        return fn.isEmpty() ? ln : fn + " " + ln.charAt(0) + ".";
    }
}
