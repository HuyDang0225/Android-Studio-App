package com.example.sportsconnect;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.util.List;

public class ChatDetailFragment extends Fragment {

    private static final String ARG_GAME_ID = "game_id";
    private String gameId;
    private TextView messagesView;

    public static ChatDetailFragment newInstance(String gameId) {
        ChatDetailFragment fragment = new ChatDetailFragment();
        Bundle args = new Bundle();
        args.putString(ARG_GAME_ID, gameId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_chat_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        gameId = requireArguments().getString(ARG_GAME_ID);
        Game game = JoinedGamesStore.getGame(gameId);
        if (game == null) {
            getParentFragmentManager().popBackStack();
            return;
        }

        TextView title = view.findViewById(R.id.tvChatDetailTitle);
        TextView details = view.findViewById(R.id.tvChatDetailDetails);
        messagesView = view.findViewById(R.id.tvChatMessages);
        EditText messageInput = view.findViewById(R.id.etChatMessage);
        Button sendButton = view.findViewById(R.id.btnSendMessage);

        title.setText(game.getTitle());
        details.setText(game.getSport() + " • " + game.getLocationAndTime());
        refreshMessages();

        sendButton.setOnClickListener(v -> {
            JoinedGamesStore.sendMessage(requireContext(), gameId,
                    messageInput.getText().toString(), new JoinedGamesStore.OperationCallback() {
                        @Override
                        public void onSuccess() {
                            messageInput.setText("");
                            refreshMessages();
                        }

                        @Override
                        public void onError(Exception exception) {
                            Toast.makeText(getContext(),
                                    "Message could not be saved.",
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }

    private void refreshMessages() {
        JoinedGamesStore.loadMessages(requireContext(), gameId,
                new JoinedGamesStore.MessagesCallback() {
                    @Override
                    public void onChanged(List<String> messages) {
                        if (isAdded()) {
                            renderMessages(messages);
                        }
                    }

                    @Override
                    public void onError(Exception exception) {
                        if (isAdded()) {
                            Toast.makeText(getContext(),
                                    "Unable to load saved messages.",
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void renderMessages(List<String> messages) {
        StringBuilder text = new StringBuilder();
        for (String message : messages) {
            if (text.length() > 0) {
                text.append("\n\n");
            }
            text.append(message);
        }
        messagesView.setText(text.length() == 0
                ? "No messages yet. Start the conversation."
                : text.toString());
    }
}
