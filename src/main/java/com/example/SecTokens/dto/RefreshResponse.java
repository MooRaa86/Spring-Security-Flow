package com.example.SecTokens.dto;


import lombok.*;

@Setter @Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RefreshResponse {
    private String newAccessToken;
}
