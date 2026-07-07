package com.example.fama.models.response;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IamResponse<P> implements Serializable {
    private String message;
    private P payload;
    private boolean success;

    public static <P> IamResponse<P> success(P payload) {
        return new IamResponse<P>("success", payload, true);
    }

//    public static <P extends Serializable> IamResponse<P> createSuccessful(P payload) {
//        return new IamResponse<>(StringUtils.EMPTY, payload, true);
//    }

//    public static <P extends Serializable> IamResponse<P> createSuccessfulWithNewToken(P payload) {
//        return new IamResponse<>(ApiMessage.TOKEN_CREATED_OR_UPDATED.getMessage(), payload, true);
//    }
}

