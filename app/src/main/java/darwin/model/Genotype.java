package darwin.model;
import java.util.Random;

public class Genotype {
    private int[] genes;
    private int currentGeneIndex;
    private final Random random = new Random();

    //konstruktor dla pierwszych zwierząt, które nie mają przodków
    Genotype(int size){
        this.genes =  new int[size];

        //losowy generaotr genów
        for (int i = 0; i < size; i++){
            this.genes[i] = random.nextInt(8);
        }

        //losowanie pierwszego genu od którego zwierzak zacznie życie
        this.currentGeneIndex = random.nextInt(size);
    }

    //konstruktor dla potomnych zwierząt
    Genotype(Genotype p1, Genotype p2, int energyP1, int energyP2, int minMutations, int maxMutations ){
        int size = p1.genes.length;
        this.genes = new int[size];


        //ustalenie silniejszego genotypu i słabszego genotypu na podstawie ich energii
        Genotype strongerGenotype;
        Genotype weakerGenotype;
        int strongerEnergy;

        if (energyP1 >= energyP2){
            strongerEnergy = energyP1;
            strongerGenotype = p1;
            weakerGenotype = p2;
        } else {
            strongerEnergy = energyP2;
            strongerGenotype = p2;
            weakerGenotype = p1;
        }

        int totalEnergy = energyP1 + energyP2;
        int qtyGenesFromStronger = (strongerEnergy * size) / totalEnergy;
        int qtyGenesFromWeaker = size -  qtyGenesFromStronger;

        // losowanie strony genotypu z której zostanie wzięta część osobnika silniejszego
        boolean strongerFromLeft = random.nextBoolean();

        if (strongerFromLeft){
            System.arraycopy(strongerGenotype.genes, 0, this.genes, 0, qtyGenesFromStronger);
            System.arraycopy(weakerGenotype.genes, qtyGenesFromStronger, this.genes, qtyGenesFromStronger, qtyGenesFromWeaker);

        } else {
            System.arraycopy(weakerGenotype.genes, 0, this.genes, 0, qtyGenesFromWeaker);
            System.arraycopy(strongerGenotype.genes, qtyGenesFromWeaker, this.genes, qtyGenesFromWeaker, qtyGenesFromStronger);
        }

        //Mutacje - losowanie ile genów zostanie zmutowanych, które geny zostaną zmutowane i jakie będą nowe wartości

        int mutationCount = random.nextInt(minMutations, maxMutations+1);
        for (int i = 0; i < mutationCount; i++){
            int indexToMutate = random.nextInt(size);
            int newGene = random.nextInt(8);

            while(newGene == this.genes[indexToMutate]){
                newGene = random.nextInt(8);
            }
            this.genes[indexToMutate] = newGene;
        }

        //losowanie pierwszego genu od którego zwierzak zacznie życie
        this.currentGeneIndex = random.nextInt(size);

    }

    //przesuwamy gen od razu na następny dzień
    public int nextGene(){
        int gene = genes[currentGeneIndex];
        currentGeneIndex = (currentGeneIndex+1)%genes.length;
        return gene;
    }


    // MOŻE SIĘ PRZYDAĆ? Ew. usuniemy
    public int[] getGenes(){
        return genes;
    }

    // MOŻE SIĘ PRZYDAĆ? Ew. usuniemy
    public int getCurrentGeneIndex(){
        return currentGeneIndex;
    }




}
