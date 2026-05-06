package com.example.musicplayerkabi;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    TextView tvTitle, tvArtist;
    Button btnPrev, btnPlayPause, btnNext;
    SeekBar seekBar;

    MediaPlayer mediaPlayer;
    Handler handler = new Handler();

    int currentSongIndex = 0;

    int[] songs = {
            R.raw.song1,
            R.raw.song2,
            R.raw.song3
    };

    String[] songTitles = {
            "Nenjukkul Peidhidum",
            "Yathe Yethe",
            "Rolex BGM"
    };

    String[] songArtists = {
            "Harris Jayaraj",
            "G V Prakash Kumar",
            "Anirudh Ravichander"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setVolumeControlStream(AudioManager.STREAM_MUSIC);

        tvTitle = findViewById(R.id.tvTitle);
        tvArtist = findViewById(R.id.tvArtist);
        btnPrev = findViewById(R.id.btnPrev);
        btnPlayPause = findViewById(R.id.btnPlayPause);
        btnNext = findViewById(R.id.btnNext);
        seekBar = findViewById(R.id.seekBar);

        loadSong(currentSongIndex);

        btnPlayPause.setOnClickListener(v -> {
            if (mediaPlayer != null) {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                    btnPlayPause.setText("▶");
                } else {
                    mediaPlayer.start();
                    btnPlayPause.setText("||");
                    updateSeekBar();
                }
            }
        });

        btnNext.setOnClickListener(v -> {
            changeSong(true);
        });

        btnPrev.setOnClickListener(v -> {
            changeSong(false);
        });

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (mediaPlayer != null && fromUser) {
                    mediaPlayer.seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void changeSong(boolean isNext) {

        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }

        if (isNext) {
            currentSongIndex++;
            if (currentSongIndex >= songs.length)
                currentSongIndex = 0;
        } else {
            currentSongIndex--;
            if (currentSongIndex < 0)
                currentSongIndex = songs.length - 1;
        }

        loadSong(currentSongIndex);
    }

    private void loadSong(int index) {

        mediaPlayer = MediaPlayer.create(this, songs[index]);

        if (mediaPlayer == null) {
            tvTitle.setText("Error Loading Song");
            return;
        }

        mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);

        tvTitle.setText(songTitles[index]);
        tvArtist.setText(songArtists[index]);

        seekBar.setProgress(0);
        seekBar.setMax(mediaPlayer.getDuration());

        mediaPlayer.start();
        btnPlayPause.setText("||");

        updateSeekBar();

        mediaPlayer.setOnCompletionListener(mp -> changeSong(true));
    }

    private void updateSeekBar() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            seekBar.setProgress(mediaPlayer.getCurrentPosition());
            handler.postDelayed(this::updateSeekBar, 500);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
