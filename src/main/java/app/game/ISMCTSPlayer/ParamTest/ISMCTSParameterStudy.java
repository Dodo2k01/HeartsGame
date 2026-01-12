package app.game.ISMCTSPlayer.ParamTest;

import java.util.List;

/**
 * defines parameter configurations and evaluation settings for systematic ISMCTS fine-tuning experiments
 * this class does not execute experiments
 * it only specifies which configurations should be tested and against which opponent types
 */

public final class ISMCTSParameterStudy {

    /**
     * parameter grid to be tested
     * values are chosen to cover:
     * -low/medium/high search effort
     * -conservative vs exploratory behavior
     */

    public static final List<ParameterConfig> PARAMETER_CONFIGS = List.of(new ParameterConfig(200, 0.5), new ParameterConfig(300, 0.6), new ParameterConfig(500, 0.7), new ParameterConfig(700, 0.8), new ParameterConfig(1000, 1.0));

    /**
     * opponent settings against which each parameter configuration should be evaluated
     * this allows measuring:
     * -absolute strength
     * -strategic quality
     * -relative strength
     */

    public static final List<OpponentSetting> OPPONENT_SETTINGS = List.of(OpponentSetting.RANDOM, OpponentSetting.RULE_BASED, OpponentSetting.ISMCTS);

    private ISMCTSParameterStudy(){
        //prevent instantiation
    }

}
