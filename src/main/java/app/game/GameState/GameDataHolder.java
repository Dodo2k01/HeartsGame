package app.game.GameState;

import app.game.Card;
import java.util.List;

public record GameDataHolder(
    int roundNumber,
    int trickNumber,
    int firstPlayerOffset,
    boolean discardPhase,
    boolean heartsBroken,
    boolean stop,
    List<Card> pile,
    int[] scores,
    long[] playerHandMasks,
    long[] playerCollectedMasks,
    long[] discardedCardsMasks,
    long[] voidSuitsMasks,
    long[] playedCardsMask) {}
