package hydraulic;

/**
 * Represents a source of water, i.e. the initial element for the simulation.
 *
 * Lo status of the source is defined through the method
 * {@link #setFlow(double) setFlow()}.
 */
public class Source extends Element {
	private double flow;

	/**
	 * constructor
	 * @param name name of the source element
	 */
	public Source(String name) {
		super(name, 1);
	}

	/**
	 * Define the flow of the source to be used during the simulation
	 *
	 * @param flow flow of the source (in cubic meters per hour)
	 */
	public void setFlow(double flow){
		this.flow = flow;
	}

	@Override
	void startSimulation(SimulationObserver observer, boolean enableMaxFlowCheck) {
		simulate(SimulationObserver.NO_FLOW, observer, enableMaxFlowCheck);
	}

	@Override
	void simulate(double inputFlow, SimulationObserver observer, boolean enableMaxFlowCheck) {
		notifyFlow(observer, SimulationObserver.NO_FLOW, false, flow);
		Element output = getOutput();
		if (output != null) {
			output.simulate(flow, observer, enableMaxFlowCheck);
		}
	}

	@Override 
	public void setMaxFlow (double maxFlow){ }

}
