package darwin.model;

import java.util.Random;

public class RandomMutationStrategy implements IMutationStrategy {

    private final Random random = new Random();

    @Override
    public void mutate(int[] genes, int minMutations, int maxMutations) {
        int size = genes.length;

        //Mutacje - losowanie ile genów zostanie zmutowanych, które geny zostaną zmutowane i jakie będą nowe wartości

        int mutationCount = random.nextInt(minMutations, maxMutations + 1);
        for (int i = 0; i < mutationCount; i++){
            int indexToMutate = random.nextInt(size);
            int newGene = random.nextInt(8);

            while(newGene == genes[indexToMutate]){
                newGene = random.nextInt(8);
            }
            genes[indexToMutate] = newGene;
        }
    }
}