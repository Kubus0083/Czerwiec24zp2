package com.example.czerwiec24zp2;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private static final String DATA_FILE_NAME = "Data.txt";

    private static class Album {
        final String artist;
        final String title;
        final int songsNumber;
        final int year;
        int downloadNumber;

        Album(String artist, String title, int songsNumber, int year, int downloadNumber) {
            this.artist = artist;
            this.title = title;
            this.songsNumber = songsNumber;
            this.year = year;
            this.downloadNumber = downloadNumber;
        }
    }

    private final List<Album> albums = new ArrayList<>();
    private final Random random = new Random();

    private int currentIndex = 0;

    private TextView tvArtist;
    private TextView tvAlbum;
    private TextView tvSongsNumber;
    private TextView tvYear;
    private TextView tvDownloads;
    private TextView tvAlbumPosition;
    private EditText etSearchQuery;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvArtist = findViewById(R.id.tvArtist);
        tvAlbum = findViewById(R.id.tvAlbum);
        tvSongsNumber = findViewById(R.id.tvSongsNumber);
        tvYear = findViewById(R.id.tvYear);
        tvDownloads = findViewById(R.id.tvDownloads);
        tvAlbumPosition = findViewById(R.id.tvAlbumPosition);
        etSearchQuery = findViewById(R.id.etSearchQuery);

        ImageButton btnPrevAlbum = findViewById(R.id.btnPrevAlbum);
        ImageButton btnNextAlbum = findViewById(R.id.btnNextAlbum);
        Button btnDownload = findViewById(R.id.btnDownload);
        Button btnRandomAlbum = findViewById(R.id.btnRandomAlbum);
        Button btnTopAlbum = findViewById(R.id.btnTopAlbum);
        Button btnSearchAlbum = findViewById(R.id.btnSearchAlbum);

        loadAlbumsFromAssets();

        if (!albums.isEmpty()) {
            currentIndex = 0;
            displayCurrentAlbum();
        }

        btnPrevAlbum.setOnClickListener(v -> showPreviousAlbum());
        btnNextAlbum.setOnClickListener(v -> showNextAlbum());
        btnDownload.setOnClickListener(v -> incrementCurrentAlbumDownloads());
        btnRandomAlbum.setOnClickListener(v -> showRandomAlbum());
        btnTopAlbum.setOnClickListener(v -> showMostDownloadedAlbum());
        btnSearchAlbum.setOnClickListener(v -> searchAlbum());
    }

    private void loadAlbumsFromAssets() {
        albums.clear();
        List<String> blockLines = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(getAssets().open(DATA_FILE_NAME), StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    addAlbumIfValid(blockLines);
                    blockLines.clear();
                } else {
                    blockLines.add(trimmed);
                }
            }
            addAlbumIfValid(blockLines);
        } catch (IOException e) {
            Toast.makeText(this, "Błąd odczytu pliku Data.txt", Toast.LENGTH_SHORT).show();
        }
    }

    private void addAlbumIfValid(List<String> lines) {
        if (lines.size() < 5) {
            return;
        }
        try {
            String artist = lines.get(0);
            String title = lines.get(1);
            int songsNumber = Integer.parseInt(lines.get(2));
            int year = Integer.parseInt(lines.get(3));
            int downloadNumber = Integer.parseInt(lines.get(4));
            albums.add(new Album(artist, title, songsNumber, year, downloadNumber));
        } catch (NumberFormatException ignored) {
        }
    }

    private void showPreviousAlbum() {
        if (albums.isEmpty()) {
            return;
        }
        currentIndex = (currentIndex - 1 + albums.size()) % albums.size();
        displayCurrentAlbum();
    }

    private void showNextAlbum() {
        if (albums.isEmpty()) {
            return;
        }
        currentIndex = (currentIndex + 1) % albums.size();
        displayCurrentAlbum();
    }

    private void incrementCurrentAlbumDownloads() {
        if (albums.isEmpty()) {
            return;
        }
        Album current = albums.get(currentIndex);
        current.downloadNumber++;
        displayCurrentAlbum();
    }

    private void showRandomAlbum() {
        if (albums.size() <= 1) {
            return;
        }
        int nextRandom = random.nextInt(albums.size());
        if (nextRandom == currentIndex) {
            nextRandom = (currentIndex + 1) % albums.size();
        }
        currentIndex = nextRandom;
        displayCurrentAlbum();
    }

    private void showMostDownloadedAlbum() {
        if (albums.isEmpty()) {
            return;
        }
        int maxIndex = 0;
        for (int i = 1; i < albums.size(); i++) {
            if (albums.get(i).downloadNumber > albums.get(maxIndex).downloadNumber) {
                maxIndex = i;
            }
        }
        currentIndex = maxIndex;
        displayCurrentAlbum();
    }

    private void searchAlbum() {
        if (albums.isEmpty()) {
            return;
        }
        String query = etSearchQuery.getText().toString().trim().toLowerCase(Locale.ROOT);
        if (query.isEmpty()) {
            Toast.makeText(this, "Wpisz frazę do wyszukania", Toast.LENGTH_SHORT).show();
            return;
        }

        for (int i = 0; i < albums.size(); i++) {
            int candidateIndex = (currentIndex + 1 + i) % albums.size();
            Album album = albums.get(candidateIndex);
            if (album.artist.toLowerCase(Locale.ROOT).contains(query)
                    || album.title.toLowerCase(Locale.ROOT).contains(query)) {
                currentIndex = candidateIndex;
                displayCurrentAlbum();
                return;
            }
        }

        Toast.makeText(this, "Nie znaleziono pasującego albumu", Toast.LENGTH_SHORT).show();
    }

    private void displayCurrentAlbum() {
        Album current = albums.get(currentIndex);
        tvArtist.setText(current.artist);
        tvAlbum.setText(current.title);
        tvSongsNumber.setText(current.songsNumber + " utworów");
        tvYear.setText(String.valueOf(current.year));
        tvDownloads.setText(String.valueOf(current.downloadNumber));
        tvAlbumPosition.setText("Album " + (currentIndex + 1) + " z " + albums.size());
    }
}