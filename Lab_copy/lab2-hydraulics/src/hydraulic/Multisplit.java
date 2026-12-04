package hydraulic;

/**
 * Represents a multisplit element, an extension of the Split that allows many outputs
 * 
 * During the simulation each downstream element will
 * receive a stream that is determined by the proportions.
 */

public class Multisplit extends Split {

	private double[] proportions;

	/**
	 * Constructor
	 * @param name the name of the multi-split element
	 * @param numOutput the number of outputs
	 */
	public Multisplit(String name, int numOutput) {
		super(name, numOutput);
		this.proportions = new double[numOutput];
	}

	@Override 
	public void connect (Element el, int exit){
		connectOutput(el, exit);
	}

	@Override 
	public Element[] getOutputs (){
		Element[] outputs = new Element[getOutputCount()];
		for (int i = 0; i < outputs.length; i++) {
			outputs[i] = getOutputAt(i);
		}
		return outputs;
	}

	@Override
	void simulate(double inputFlow, SimulationObserver observer, boolean enableMaxFlowCheck) {
		double[] outputFlows = new double[getOutputCount()];
		for (int i = 0; i < outputFlows.length; i++) {
			outputFlows[i] = proportions[i] * inputFlow;
		}
		notifyFlow(observer, inputFlow, enableMaxFlowCheck, outputFlows);
		for (int i = 0; i < outputFlows.length; i++) {
			Element output = getOutputAt(i);
			if (output != null) {
				output.simulate(outputFlows[i], observer, enableMaxFlowCheck);
			}
		}
	}
	
	/**
	 * Define the proportion of the output flows w.r.t. the input flow.
	 * 
	 * The sum of the proportions should be 1.0 and 
	 * the number of proportions should be equals to the number of outputs.
	 * Otherwise a check would detect an error.
	 * 
	 * @param proportions the proportions of flow for each output
	 */
	public void setProportions(double... proportions) {
		this.proportions = proportions.clone();
	}
	
}
