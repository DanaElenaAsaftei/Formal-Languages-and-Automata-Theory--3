import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/*A class that models NFAs. States are just strings while labels
 * are characters. 
 */
public class NFA {
    private Set<String> states;
    private String initialState;
    private Set<String> finalStates;
    private Map<String, Map<Character, Set<String>>> transitions;
    private static final char EPSILON = '$';
    /*
     * A constructor that builds a NFA with the set of state names
     * given as arguments.
     */
    public NFA(String[] stateList) {
        this.states = new HashSet<String>(Arrays.asList(stateList));
        this.finalStates = new HashSet<>();
        this.transitions = new HashMap<>();
    }

    // Method that adds a non-epsilon transition.
    public void addTransition(String currentState, char label, String nextState) {
        if (states.contains(currentState) && states.contains(nextState)) {
            // Si no tenim transició per aquest estat, creem un nou map amb la transició
            if (!transitions.containsKey(currentState)) {
                Map<Character, Set<String>> newTransition = new HashMap<>();
                Set<String> newTransState = new HashSet<>();
                newTransState.add(nextState);
                newTransition.put(label, newTransState);
                transitions.put(currentState, newTransition);
            } else {
                // Si ja existeix no cal crear un nou map, simplement afegim la transició
                // per exemple podem tenir (q1, '1') -> q2 i després (q1, '0') -> q3 sent q1 clau repetida al map
                Map<Character, Set<String>> trans = transitions.get(currentState);
                if(trans.containsKey(label)) transitions.get(currentState).get(label).add(nextState);
                else {
                    Set<String> newTransState = new HashSet<>();
                    newTransState.add(nextState);
                    trans.put(label, newTransState);
                }
            }
        } else {
            throw new IllegalArgumentException("L'estat no es troba entre els possibles del NFA");
        }
    }

    // Method that adds an epsilon transition.
    public void addEpsilonTransition(String currentState, String nextState) {
        addTransition(currentState, EPSILON, nextState);
    }

    /* Mark a state in the DFA as final */
    public void addFinalState(String text) {
        if (states.contains(text)) {
            this.finalStates.add(text);
        } else {
            throw new IllegalArgumentException("L'estat no es troba entre els possibles del NFA");
        }
    }

    /* Establish the initial state */
    public void setInitialState(String text) {
        if (states.contains(text)) {
            this.initialState = text;
        } else {
            throw new IllegalArgumentException("L'estat no es troba entre els possibles del NFA");
        }
    }

    /*
     * Given an input string, this method outputs true if the NFA accepts it.
     * Otherwise it outputs false.
     */
    public Boolean accept(String string) {
        // If no final states defined DFA evaluation will always fail
        if (finalStates.size() < 1) return false;

        Set<String> currentStates = new HashSet<String>(), candidateStates;
        currentStates.add(initialState);

        if (string.isEmpty()) {
            string = ""+ EPSILON + "";
        }
        
        for(int trans : string.chars().toArray()) {
            candidateStates = new HashSet<String>(); // List of possible branches to keep track of
            for(String s : currentStates) {
                Map<Character, Set<String>> transMap = transitions.get(s);
                
                if(transMap != null) {
                    Set<String> aux = transMap.get((char)trans);
                    if(aux != null) candidateStates.addAll(aux);
                    
                    aux = transMap.get(EPSILON);
                    if(aux != null) {
                        candidateStates = getCheckEpsilonStates(aux, (char)trans, candidateStates); 
                    }
                }
            }
            currentStates = candidateStates;
        }

        boolean isValid = false;
        for(String s : currentStates) if(finalStates.contains(s)) { isValid = true; break; }
        return isValid;
    }

    public Set<String> getCheckEpsilonStates(Set<String> aux, char charTrans, Set<String> candidateStates) {
        Set<String> epsilonStates = new HashSet<>();
        for(String epsilonState : aux) {
            epsilonStates = transitions.get(epsilonState).get(charTrans);
            if (epsilonState != null && epsilonStates != null) candidateStates.addAll(epsilonStates);
        }
        return candidateStates;
    }

}
