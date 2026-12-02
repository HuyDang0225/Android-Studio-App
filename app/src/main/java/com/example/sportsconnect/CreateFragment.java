package com.example.sportsconnect;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

public class CreateFragment extends Fragment {

    private SharedViewModel sharedViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_create, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize the SharedViewModel scoped to the Activity
        sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);

        EditText etGameTitle = view.findViewById(R.id.etGameTitle);
        EditText etSportType = view.findViewById(R.id.etSportType);
        EditText etPeopleCount = view.findViewById(R.id.edittext_people_count);
        EditText etLocation = view.findViewById(R.id.edittext_location);
        EditText etDate = view.findViewById(R.id.edittext_date);
        EditText etTime = view.findViewById(R.id.edittext_time);
        Button btnCreateEvent = view.findViewById(R.id.btn_create_event);

        btnCreateEvent.setOnClickListener(v -> {
            String title = etGameTitle.getText().toString().trim();
            String sport = etSportType.getText().toString().trim();
            String location = etLocation.getText().toString().trim();
            String people = etPeopleCount.getText().toString().trim();
            String date = etDate.getText().toString().trim();
            String time = etTime.getText().toString().trim();

            if (!title.isEmpty() && !sport.isEmpty() && !location.isEmpty() && !people.isEmpty() && !date.isEmpty() && !time.isEmpty()) {
                // Parse the people string to an integer
                int maxPlayers = 0;
                try {
                    if (!people.isEmpty()) {
                        maxPlayers = Integer.parseInt(people);
                    }
                } catch (NumberFormatException e) {
                        maxPlayers = 0;
                }

                // Create a new Game object matching your POJO structure
                // (Adjust parameters based on your Game.java constructor fields)
                Game newGame = new Game(title, sport, location, date + " " + time, 1, maxPlayers);

                // Push to shared ViewModel
                sharedViewModel.addGame(newGame);

                Toast.makeText(getContext(), "Event Created Successfully!", Toast.LENGTH_SHORT).show();

                // Clear inputs
                etGameTitle.setText("");
                etSportType.setText("");
                etLocation.setText("");
                etPeopleCount.setText("");
                etDate.setText("");
                etTime.setText("");

                // Automatically switch user back to the Discover tab to see their new game
//                if (getActivity() instanceof MainActivity) {
//                    ((MainActivity) getActivity()).switchToDiscoverTab();
//                }

            } else {
                Toast.makeText(getContext(), "Please fill in all required fields", Toast.LENGTH_SHORT).show();
            }
        });
    }
}