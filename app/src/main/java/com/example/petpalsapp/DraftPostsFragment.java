package com.example.petpalsapp;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class DraftPostsFragment extends Fragment {

    private static final String ARG_USERNAME = "username";

    String loggedUsername;
    RecyclerView recyclerView;
    AppDBHelper db;

    LinearLayout noDATA;

    public static DraftPostsFragment newInstance(String username) {
        DraftPostsFragment fragment = new DraftPostsFragment();
        Bundle b = new Bundle();
        b.putString(ARG_USERNAME, username);
        fragment.setArguments(b);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getArguments() != null) {
            loggedUsername = getArguments().getString(ARG_USERNAME);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_draft_posts, container, false);

        recyclerView = view.findViewById(R.id.recyclerDraftPosts);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        noDATA=view.findViewById(R.id.noData);

        db = new AppDBHelper(getContext());

        loadDraftPosts();

        return view;
    }

    private void loadDraftPosts() {
        Cursor cursor = db.getDraftPosts(loggedUsername);
        DraftPostAdapter adapter =
                new DraftPostAdapter(getContext(), cursor, loggedUsername);
        recyclerView.setAdapter(adapter);
        if (cursor.getCount()==0){
            recyclerView.setVisibility(View.GONE);
            noDATA.setVisibility(View.VISIBLE);
        }
    }
}
