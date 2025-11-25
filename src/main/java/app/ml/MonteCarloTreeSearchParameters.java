package app.ml;

public class MonteCarloTreeSearchParameters {
  private int numIterations;
  private int maxDepth;

  public MonteCarloTreeSearchParameters(Builder builder) {
    if (builder.numIterations <= 0) {
      throw new IllegalArgumentException("Number of iterations must be greater than 0");
    }
    if (builder.maxDepth <= 0) {
      throw new IllegalArgumentException("Max depth must be greater than 0");
    }

    this.numIterations = builder.numIterations;
    this.maxDepth = builder.maxDepth;
  }

  public int getNumIterations() {
    return this.numIterations;
  }

  public int getMaxDepth() {
    return this.maxDepth;
  }

  public static class Builder {
    private int numIterations = 10000;
    private int maxDepth = 1000;

    public Builder numIterations(int numIterations) {
      this.numIterations = numIterations;
      return this;
    }

    public Builder maxDepth(int maxDepth) {
      this.maxDepth = maxDepth;
      return this;
    }

    public MonteCarloTreeSearchParameters build() {
      return new MonteCarloTreeSearchParameters(this);
    }
  }
}
