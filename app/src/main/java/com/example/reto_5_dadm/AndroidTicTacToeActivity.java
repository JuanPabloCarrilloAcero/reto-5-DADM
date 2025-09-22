package com.example.reto_5_dadm;

import android.app.AlertDialog;
import android.app.Dialog;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.reto_5_dadm.game.TicTacToeGame;
import com.example.reto_5_dadm.view.BoardView;

public class AndroidTicTacToeActivity extends AppCompatActivity {

    private static final long RESTART_DELAY_MS = 1500;
    private static final int DIALOG_DIFFICULTY_ID = 0;
    private static final int DIALOG_QUIT_ID = 1;

    private TextView mInfoTextView;
    private TextView mScoreHumanTv, mScoreTiesTv, mScoreAndroidTv, mDifficultyText;

    private BoardView mBoardView;
    private TicTacToeGame mGame;

    private boolean mGameOver = false;
    private int mHumanWins = 0, mComputerWins = 0, mTies = 0;
    private MediaPlayer mHumanMediaPlayer;
    private MediaPlayer mComputerMediaPlayer;
    private MediaPlayer mWinMediaPlayer;

    private boolean mHumanStarts = true;
    private final OnTouchListener mTouchListener = new OnTouchListener() {
        @Override
        public boolean onTouch(View v, MotionEvent event) {
            if (mGameOver) return false;
            if (event.getAction() != MotionEvent.ACTION_DOWN) return false;

            int col = Math.max(0, Math.min(2, (int) (event.getX() / mBoardView.getBoardCellWidth())));
            int row = Math.max(0, Math.min(2, (int) (event.getY() / mBoardView.getBoardCellHeight())));
            int pos = row * 3 + col;

            if (!setMove(TicTacToeGame.HUMAN_PLAYER, pos)) return false;

            int winner = mGame.checkForWinner();
            if (winner == 0) {
                mInfoTextView.setText(getString(R.string.turn_computer));
                int move = mGame.getComputerMove();
                if (move != -1) setMove(TicTacToeGame.COMPUTER_PLAYER, move);
                winner = mGame.checkForWinner();
            }

            if (winner == 0) {
                mInfoTextView.setText(getString(R.string.turn_human));
            } else {
                mGameOver = true;
                mWinMediaPlayer.start();

                if (winner == 1) {
                    mInfoTextView.setText(getString(R.string.result_tie));
                    mTies++;
                } else if (winner == 2) {
                    mInfoTextView.setText(getString(R.string.result_human_wins));
                    mHumanWins++;
                } else {
                    mInfoTextView.setText(getString(R.string.result_computer_wins));
                    mComputerWins++;
                }

                updateScoreboard();
                mHumanStarts = !mHumanStarts;
                scheduleAutoRestart();
            }

            return false;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main);

        mGame = new TicTacToeGame();

        mBoardView = findViewById(R.id.board);
        mInfoTextView = findViewById(R.id.information);
        mScoreHumanTv = findViewById(R.id.score_human);
        mScoreTiesTv = findViewById(R.id.score_ties);
        mScoreAndroidTv = findViewById(R.id.score_android);
        mDifficultyText = findViewById(R.id.difficulty_text);

        mBoardView.setGame(mGame);
        mBoardView.setOnTouchListener(mTouchListener);

        updateScoreboard();
        updateDifficultyText();

        startNewGame();
    }

    private void updateDifficultyText() {
        TicTacToeGame.DifficultyLevel level = mGame.getDifficultyLevel();
        String label;
        switch (level) {
            case Easy:
                label = getString(R.string.difficulty_easy);
                break;
            case Harder:
                label = getString(R.string.difficulty_harder);
                break;
            case Expert:
                label = getString(R.string.difficulty_expert);
                break;
            default:
                label = level.toString();
        }
        mDifficultyText.setText(getString(R.string.current_difficulty, label));
    }

    private void startNewGame() {
        mGame.clearBoard();
        mGameOver = false;

        mBoardView.invalidate();

        if (mHumanStarts) {
            mInfoTextView.setText(getString(R.string.first_human));
        } else {
            mInfoTextView.setText(getString(R.string.turn_computer));
            int move = mGame.getComputerMove();
            if (move != -1) setMove(TicTacToeGame.COMPUTER_PLAYER, move);
            mInfoTextView.setText(getString(R.string.turn_human));
        }
    }

    private boolean setMove(char player, int location) {
        if (mGame.setMove(player, location)) {
            mBoardView.invalidate();

            if (player == TicTacToeGame.HUMAN_PLAYER) {
                mHumanMediaPlayer.start();
            } else if (player == TicTacToeGame.COMPUTER_PLAYER) {
                mComputerMediaPlayer.start();
            }
            return true;
        }
        return false;
    }

    private void updateScoreboard() {
        mScoreHumanTv.setText(getString(R.string.score_human, mHumanWins));
        mScoreTiesTv.setText(getString(R.string.score_ties, mTies));
        mScoreAndroidTv.setText(getString(R.string.score_android, mComputerWins));
    }

    private void scheduleAutoRestart() {
        mInfoTextView.append(" " + getString(R.string.auto_restart_hint));
        mInfoTextView.postDelayed(this::startNewGame, RESTART_DELAY_MS);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.new_game) {
            startNewGame();
            return true;
        } else if (id == R.id.ai_difficulty) {
            showDialog(DIALOG_DIFFICULTY_ID);
            return true;
        } else if (id == R.id.quit) {
            showDialog(DIALOG_QUIT_ID);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected Dialog onCreateDialog(int id) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        Dialog dialog = null;

        switch (id) {
            case DIALOG_DIFFICULTY_ID: {
                builder.setTitle(R.string.difficulty_choose);
                final CharSequence[] levels = new CharSequence[]{getString(R.string.difficulty_easy), getString(R.string.difficulty_harder), getString(R.string.difficulty_expert)};
                int selected = mGame.getDifficultyLevel().ordinal();
                builder.setSingleChoiceItems(levels, selected, (d, which) -> {
                    d.dismiss();
                    TicTacToeGame.DifficultyLevel level = TicTacToeGame.DifficultyLevel.values()[which];
                    mGame.setDifficultyLevel(level);
                    Toast.makeText(getApplicationContext(), levels[which], Toast.LENGTH_SHORT).show();
                    updateDifficultyText();
                });
                dialog = builder.create();
                break;
            }
            case DIALOG_QUIT_ID: {
                builder.setMessage(R.string.quit_question).setCancelable(false).setPositiveButton(R.string.yes, (dialog1, which) -> finish()).setNegativeButton(R.string.no, null);
                dialog = builder.create();
                break;
            }
        }
        return dialog;
    }

    @Override
    protected void onResume() {
        super.onResume();
        mHumanMediaPlayer = MediaPlayer.create(getApplicationContext(), R.raw.press);
        mComputerMediaPlayer = MediaPlayer.create(getApplicationContext(), R.raw.unpress);
        mWinMediaPlayer = MediaPlayer.create(getApplicationContext(), R.raw.level_up);
    }

    @Override
    protected void onPause() {
        super.onPause();
        mHumanMediaPlayer.release();
        mComputerMediaPlayer.release();
        mWinMediaPlayer.release();
    }
}
