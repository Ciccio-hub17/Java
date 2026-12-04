package hydraulic;

import java.util.Arrays;

/**
 * Main class that acts as a container of the elements for
 * the simulation of a hydraulics system
 * 
 */
public class HSystem {

	private static final int MAX_ELEMENTS = 100;
	private final Element[] elements = new Element[MAX_ELEMENTS];
	private int nElements = 0;


// R1
	/**
	 * Adds a new element to the system
	 * 
	 * @param elem the new element to be added to the system
	 */
	public void addElement(Element elem){
		elements[nElements++] = elem;
	}

	/**
	 * returns the number of elements currently present in the system
	 * 
	 * @return count of elements
	 */
	public int size() {
        return nElements;
    }

	/**
	 * returns the element added so far to the system
	 * 
	 * @return an array of elements whose length is equal to 
	 * 							the number of added elements
	 */
	public Element[] getElements(){
		return Arrays.copyOf(elements, nElements);
	}

// R2
	/**
	 * Starts the simulation of the system.
	 * The notifications about the simulations are sent
	 * to an observer object
	 * Before starting simulation, the parameters of the
	 * elements in the system must be defined
	 * 
	 * @param observer the observer receiving notifications
	 */
	public void simulate(SimulationObserver observer){
		simulate(observer, false);
	}

	


// R4
	/**
	 * Deletes a previously added element 
	 * with the given name from the system
	 */
	public boolean deleteElement(String name) {
		int index = -1;
		for (int i = 0; i < nElements; i++){
			if (name.equals(elements[i].getName())){
				index = i;
				break;
			}
		}

		if (index < 0 || !elements[index].delete()) {
			return false;
		}
		for (int i = index; i < nElements - 1; i++) {
			elements[i] = elements[i + 1];
		}
		elements[--nElements] = null;
		return true;
	}

// R5
	/**
	 * Starts the simulation of the system; if {@code enableMaxFlowCheck} is {@code true},
	 * checks also the elements maximum flows against the input flow.
	 * If {@code enableMaxFlowCheck} is {@code false}  a normal simulation as
	 * the method {@link #simulate(SimulationObserver)} is performed.
	 * Before performing a checked simulation, the max flows of the elements in the
	 * system must be defined.
	 */
	public void simulate(SimulationObserver observer, boolean enableMaxFlowCheck) {
		for (int i = 0; i < nElements; i++) {
			elements[i].startSimulation(observer, enableMaxFlowCheck);
		}
	}

}
