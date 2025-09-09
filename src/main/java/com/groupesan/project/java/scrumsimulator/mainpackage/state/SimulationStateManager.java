package com.groupesan.project.java.scrumsimulator.mainpackage.state;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import javax.swing.JOptionPane;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import com.groupesan.project.java.scrumsimulator.mainpackage.core.ProbabilityRange;

/**
 * SimulationStateManager manages the state of a simulation, including whether it is running and
 * saving its ID.
 */
public class SimulationStateManager {
    private boolean running;
    private static final String JSON_FILE_PATH = "src/main/resources/simulation.JSON";
    private ProbabilityRange blockerProbabilityRange;
    private ProbabilityRange solutionProbabilityRange;
    private static final double DEFAULT_BLOCKER_MIN = 20.0;
    private static final double DEFAULT_BLOCKER_MAX = 40.0;
    private static final double DEFAULT_SOLUTION_MIN = 40.0;
    private static final double DEFAULT_SOLUTION_MAX = 60.0;

    /** Simulation State manager. Not running by default. */
    public SimulationStateManager() {
        this.running = false;
        loadProbabilityConfigs();
    }

    /**
     * Returns the current state of the simulation.
     *
     * @return boolean running
     */
    public boolean isRunning() {
        return running;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }

    /** Method to set the simulation state to running. */
    public void startSimulation() {
        setRunning(true);
        // Add other logic for starting the simulation
    }

    /** Method to set the simulation state to not running. */
    public void stopSimulation() {
        setRunning(false);
        // Add other logic for stopping the simulation
    }

    /**
     * Saves the details of a new simulation to a JSON file.
     *
     * @param simId The ID of the simulation.
     * @param simName The name of the simulation.
     * @param numberOfSprints The number of sprints in the simulation.
     */
    public static void saveNewSimulationDetails(
            String simId, String simName, String numberOfSprints) {
        JSONObject simulationData = getSimulationData();
        if (simulationData == null) {
            simulationData = new JSONObject();
        }

        JSONObject newSimulation = new JSONObject();
        newSimulation.put("ID", simId);
        newSimulation.put("Name", simName);
        newSimulation.put("Status", "New");
        newSimulation.put("NumberOfSprints", numberOfSprints);
        newSimulation.put("Sprints", new JSONArray());
        newSimulation.put("Events", new JSONArray());
        newSimulation.put("Users", new JSONArray());

        JSONArray simulations = simulationData.optJSONArray("Simulations");
        if (simulations == null) {
            simulations = new JSONArray();
            simulationData.put("Simulations", simulations);
        }
        simulations.put(newSimulation);

        updateSimulationData(simulationData);
    }

    private static JSONObject getSimulationData() {
        try (FileInputStream fis = new FileInputStream(JSON_FILE_PATH)) {
            JSONTokener tokener = new JSONTokener(fis);
            return new JSONObject(tokener);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error reading from simulation.JSON");
            return null;
        }
    }

    private static void updateSimulationData(JSONObject updatedData) {
        try (OutputStreamWriter writer =
                new OutputStreamWriter(
                        new FileOutputStream(JSON_FILE_PATH), StandardCharsets.UTF_8)) {
            writer.write(updatedData.toString(4));
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error writing to simulation.JSON");
        }
    }
    /**
 * Loads probability configurations from the JSON file.
 * If configurations don't exist, sets default values.
 */
private void loadProbabilityConfigs() {
    JSONObject simulationData = getSimulationData();
    if (simulationData != null) {
        JSONObject probConfig = simulationData.optJSONObject("probabilityConfig");
        if (probConfig != null) {
            try {
                double blockerMin = probConfig.optDouble("blockerMinProb", DEFAULT_BLOCKER_MIN);
                double blockerMax = probConfig.optDouble("blockerMaxProb", DEFAULT_BLOCKER_MAX);
                double solutionMin = probConfig.optDouble("solutionMinProb", DEFAULT_SOLUTION_MIN);
                double solutionMax = probConfig.optDouble("solutionMaxProb", DEFAULT_SOLUTION_MAX);
                
                // Create new probability ranges with loaded values
                blockerProbabilityRange = new ProbabilityRange(blockerMin, blockerMax);
                solutionProbabilityRange = new ProbabilityRange(solutionMin, solutionMax);
            } catch (IllegalArgumentException e) {
                // If loaded values are invalid, use defaults
                System.err.println("Invalid probability values in config file: " + e.getMessage());
                setDefaultProbabilities();
            }
        } else {
            // If no probability config exists, use defaults
            setDefaultProbabilities();
        }
    } else {
        // If no simulation data exists, use defaults
        setDefaultProbabilities();
    }
}

/**
 * Sets default probability ranges.
 */
private void setDefaultProbabilities() {
    try {
        blockerProbabilityRange = new ProbabilityRange(DEFAULT_BLOCKER_MIN, DEFAULT_BLOCKER_MAX);
        solutionProbabilityRange = new ProbabilityRange(DEFAULT_SOLUTION_MIN, DEFAULT_SOLUTION_MAX);
    } catch (IllegalArgumentException e) {
        // This should never happen with our default values, but handle just in case
        System.err.println("Error setting default probabilities: " + e.getMessage());
    }
}
/**
 * Saves probability configurations to the JSON file.
 * 
 * @param blockerRange The probability range for blocker occurrence
 * @param solutionRange The probability range for solution success
 * @throws IllegalArgumentException if either range is null or invalid
 */
public void saveProbabilityConfigs(ProbabilityRange blockerRange, ProbabilityRange solutionRange) {
    // Validate parameters
    if (blockerRange == null || solutionRange == null) {
        throw new IllegalArgumentException("Probability ranges cannot be null");
    }

    // Get current simulation data
    JSONObject simulationData = getSimulationData();
    if (simulationData == null) {
        simulationData = new JSONObject();
    }
    
    // Create probability config object
    JSONObject probConfig = new JSONObject();
    probConfig.put("blockerMinProb", blockerRange.getMinValue());
    probConfig.put("blockerMaxProb", blockerRange.getMaxValue());
    probConfig.put("solutionMinProb", solutionRange.getMinValue());
    probConfig.put("solutionMaxProb", solutionRange.getMaxValue());
    
    // Update simulation data with new probability config
    simulationData.put("probabilityConfig", probConfig);
    
    // Save to file
    updateSimulationData(simulationData);
    
    // Update local fields
    this.blockerProbabilityRange = blockerRange;
    this.solutionProbabilityRange = solutionRange;
}
/**
 * Gets the current blocker probability range.
 * 
 * @return ProbabilityRange for blocker occurrence
 */
public ProbabilityRange getBlockerProbabilityRange() {
    return blockerProbabilityRange;
}

/**
 * Gets the current solution probability range.
 * 
 * @return ProbabilityRange for solution success
 */
public ProbabilityRange getSolutionProbabilityRange() {
    return solutionProbabilityRange;
}

/**
 * Generates a random probability for blocker occurrence within the configured range.
 * 
 * @return double value within the blocker probability range
 */
public double generateBlockerProbability() {
    return blockerProbabilityRange.getRandomValue();
}

/**
 * Generates a random probability for solution success within the configured range.
 * 
 * @return double value within the solution probability range
 */
public double generateSolutionProbability() {
    return solutionProbabilityRange.getRandomValue();
}
}
