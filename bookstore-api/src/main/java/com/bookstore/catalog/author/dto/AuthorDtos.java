package com.bookstore.catalog.author.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


public class AuthorDtos {

    public record CreateAuthorRequest(
            @NotBlank @Size(max = 120) String fullName,
            @Size(max = 2000) String bio) { }


    public record UpdateAuthorRequest(
            String fullName,
            String bio) { }


    public record AuthorResponse(
            Long id,
            String fullName,
            String bio,
            String slug,
            long bookCount) { }
}
