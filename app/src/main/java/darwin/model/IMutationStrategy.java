package darwin.model;

public interface IMutationStrategy {
    void mutate(int[] genes, int minMutations, int maxMutations);
}