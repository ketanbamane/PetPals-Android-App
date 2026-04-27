package com.example.petpalsapp;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.airbnb.lottie.LottieAnimationView;

public class ViewPost extends Fragment {

    RecyclerView recyclerView;
    AppDBHelper dbHelper;

    String username;
    String userRole;
    LottieAnimationView animation;
    LinearLayout noDATA;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_view_post, container, false);

        if (getArguments() != null) {
            username = getArguments().getString("username");
            userRole = getArguments().getString("userRole");
        }

        recyclerView = view.findViewById(R.id.recyclerViewPosts);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        animation=view.findViewById(R.id.lottieAnim);
        noDATA=view.findViewById(R.id.noData);


        dbHelper = new AppDBHelper(getContext());

        Cursor cursor;

        // 🔥 ROLE BASED QUERY 🔥
        if (userRole.equalsIgnoreCase("Adopter")) {

            // USER → all posted posts
            cursor = dbHelper.getReadableDatabase().rawQuery(
                    "SELECT p.post_id, p.postby, p.content, p.image, u.Image " +
                            "FROM post p INNER JOIN appuser u " +
                            "ON p.postby = u.username " +
                            "WHERE p.status='POSTED' " +
                            "ORDER BY Random()",
                    null
            );
            if (cursor.getCount() == 0){
                recyclerView.setVisibility(View.GONE);
            noDATA.setVisibility(View.VISIBLE);
            }

        } else {

            cursor = dbHelper.getReadableDatabase().rawQuery(
                    "SELECT p.post_id, p.postby, p.content, p.image, u.Image " +
                            "FROM post p INNER JOIN appuser u " +
                            "ON p.postby = u.username " +
                            "WHERE p.status='POSTED' AND p.postby=? " +
                            "ORDER BY p.post_id DESC",
                    new String[]{username}
            );
            if (cursor.getCount() == 0){
                recyclerView.setVisibility(View.GONE);
                noDATA.setVisibility(View.VISIBLE);
            }
        }

        ViewPostAdapter adapter =
                new ViewPostAdapter(getContext(), cursor, username, userRole);

        recyclerView.setAdapter(adapter);

        return view;
    }
}
