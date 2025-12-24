import java.util.*;

public class PasswordCracker {

    // constants for the algorithm
    private static final int PASSWORD_LENGTH = 32; 
    private static final int MAX_POPULATION_SIZE = 100; 
    private static final int MAX_GENERATIONS = 1000; 
    private static final double MUTATION_PROBABILITY = 0.01; 
    private static final double CROSSOVER_PROBABILITY = 100; 
    private static String targetPassword;

    public static void main(String[] args) {
        // generate  target password
        targetPassword = createTargetPassword(PASSWORD_LENGTH);
        System.out.println("TargetPassword: " + targetPassword);

        //  create the initial population
        List<String> population = generateInitialPopulation();

        // start tracking time for performance measurement
        long startTime = System.currentTimeMillis();

        int generationCount = 0;

        // evolve the population
        while (generationCount < MAX_GENERATIONS) {
            // Sort the population by fitness (best candidates first)
            population.sort(Comparator.comparingInt(PasswordCracker::evaluateFitness).reversed());

            // check if the best candidate matches the target password
            if (evaluateFitness(population.get(0)) == PASSWORD_LENGTH) {
                long endTime = System.currentTimeMillis();
                System.out.println("Password found: " + population.get(0));
                System.out.println("Generations: " + generationCount);
                System.out.println("Time: " + (endTime - startTime) + " ms");
                return;
            }

            List<String> newgeneration = evolvePopulation(population);

            // replace the old population with the new generation
            population = newgeneration;
            generationCount++;
        }

        long endTime = System.currentTimeMillis();
        System.out.println("Failed to find the password in " + MAX_GENERATIONS + " generations.");
        System.out.println("Time: " + (endTime - startTime) + " ms");
    }

    private static String createTargetPassword(int length) {
        StringBuilder passwordBuilder = new StringBuilder();
        Random random = new Random();

        for (int i = 0; i < length; i++) {
            passwordBuilder.append(random.nextBoolean() ? "1" : "0");
        }

        return passwordBuilder.toString();
    }

    private static List<String> generateInitialPopulation() {
        List<String> population = new ArrayList<>();
        for (int i = 0; i < MAX_POPULATION_SIZE; i++) {
            population.add(createTargetPassword(PASSWORD_LENGTH));
        }
        return population;
    }

    private static int evaluateFitness(String candidate) {
        int fitnessScore = 0;
        for (int i = 0; i < PASSWORD_LENGTH; i++) {
            if (candidate.charAt(i) == targetPassword.charAt(i)) {
                fitnessScore++;
            }
        }
        return fitnessScore;
    }

    private static List<String> evolvePopulation(List<String> currentPopulation) {
        List<String> newGeneration = new ArrayList<>();
        Random random = new Random();

        while (newGeneration.size() < MAX_POPULATION_SIZE) {
            String parent1 = selectParent(currentPopulation);
            String parent2 = selectParent(currentPopulation);
            List<String> offspring = performCrossover(parent1, parent2);
            newGeneration.add(applyMutation(offspring.get(0)));
            newGeneration.add(applyMutation(offspring.get(1)));
        }

        return newGeneration;
    }

    private static String selectParent(List<String> population) {
        Random random = new Random();
        int tournamentSize = 5;

        String bestCandidate = population.get(random.nextInt(MAX_POPULATION_SIZE));

        for (int i = 1; i < tournamentSize; i++) {
            String competitor = population.get(random.nextInt(MAX_POPULATION_SIZE));
            if (evaluateFitness(competitor) > evaluateFitness(bestCandidate)) {
                bestCandidate = competitor;
            }
        }

        return bestCandidate;
    }

    private static List<String> performCrossover(String parent1, String parent2) {
        Random random = new Random();

        if (random.nextDouble() > CROSSOVER_PROBABILITY) {
            return Arrays.asList(parent1, parent2);
        }

        int crossoverPoint = random.nextInt(PASSWORD_LENGTH);
        String child1 = parent1.substring(0, crossoverPoint) + parent2.substring(crossoverPoint);
        String child2 = parent2.substring(0, crossoverPoint) + parent1.substring(crossoverPoint);

        return Arrays.asList(child1, child2);
    }

    private static String applyMutation(String candidate) {
        StringBuilder mutatedCandidate = new StringBuilder(candidate);
        Random random = new Random();

        for (int i = 0; i < PASSWORD_LENGTH; i++) {
            if (random.nextDouble() < MUTATION_PROBABILITY) {
                char currentBit = candidate.charAt(i);
                mutatedCandidate.setCharAt(i, currentBit == '1' ? '0' : '1');
            }
        }

        return mutatedCandidate.toString();
    }
}
