package com.businesselitesafrica;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface WordPressAPI {

    // Fetch all posts with featured images (without any category or search filter)
    @GET("wp/v2/posts?_embed=1")
    Call<List<Post>> getPosts();

    // Fetch posts by category ID
    @GET("wp/v2/posts?_embed=1")
    Call<List<Post>> getPostsByCategory(@Query("categories") int categoryId);

    // Fetch posts based on search query
    @GET("wp/v2/posts?_embed=1")
    Call<List<Post>> getPostsBySearch(@Query("search") String query);
}


