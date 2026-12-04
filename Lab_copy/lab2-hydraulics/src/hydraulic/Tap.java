package hydraulic;

/**
 * Represents a tap that can interrupt the flow.
 * 
 * The status of the tap is defined by the method
 * {@link #setOpen(boolean) setOpen()}.
 */

public class Tap extends Element {

	private boolean open;

	/**
	 * Constructor
	 * @param name name of the tap element
	 */
	public Tap(String name) {
		super(name, 1);
	}

	/**
	 * Set whether the tap is open or not. The status is used during the simulation.
	 *
	 * @param open opening status of the tap
	 */
	public void setOpen(boolean open){
		this.open = open;
	}

	@Override
	void simulate(double inputFlow, SimulationObserver observer, boolean enableMaxFlowCheck) {
		double outputFlow = open ? inputFlow : 0.0;
		notifyFlow(observer, inputFlow, enableMaxFlowCheck, outputFlow);
		Element output = getOutput();
		if (output != null) {
			output.simulate(outputFlow, observer, enableMaxFlowCheck);
		}
	}
	
}
