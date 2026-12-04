package mountainhuts;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Class {@code Region} represents the main facade
 * class for the mountains hut system.
 * 
 * It allows defining and retrieving information about
 * municipalities and mountain huts.
 *
 */
public class Region {

	private final String name;
	private Map<String, Municipality> municipalities = new HashMap<>();
	private Map<String, MountainHut> huts = new HashMap<>();
	private List<Range> ranges = new ArrayList<>();

	/**
	 * Create a region with the given name.
	 * 
	 * @param name
	 *            the name of the region
	 */
	public Region(String name) {
		this.name = name;
	}

	/**
	 * Return the name of the region.
	 * 
	 * @return the name of the region
	 */
	public String getName() {
		return name;
	}

	/**
	 * Return all the municipalities available.
	 * 
	 * The returned collection is unmodifiable
	 * 
	 * @return a collection of municipalities
	 */
	public Collection<Municipality> getMunicipalities() {
		return Collections.unmodifiableCollection(municipalities.values());
	}

	/**
	 * Return all the mountain huts available.
	 * 
	 * The returned collection is unmodifiable
	 * 
	 * @return a collection of mountain huts
	 */
	public Collection<MountainHut> getMountainHuts() {
		return Collections.unmodifiableCollection(huts.values());
	}

	/**
	 * Create a new municipality.
	 * Duplicates must be detected by comparing the municipality names.
	 * 
	 * @param name
	 *            the municipality name
	 * @param province
	 *            the municipality province
	 * @param altitude
	 *            the municipality altitude
	 * @return the municipality
	 * @throws HutException if the municipality already exists
	 */
	public Municipality createMunicipality(String name, String province, Integer altitude) throws HutException {
		if (municipalities.containsKey(name)){
			throw new HutException("Municipality already exists.");
		}
		Municipality m = new Municipality(name, province, altitude);
		municipalities.put(name, m);
		return m;
	}

	/**
	 * Create a new mountain hut or find it.
	 * Duplicates must be detected by comparing the mountain hut names.
	 *
	 * @param name
	 *            the mountain hut name
	 * @param category
	 *            the mountain hut category
	 * @param bedsNumber
	 *            the number of beds in the mountain hut
	 * @param municipality
	 *            the municipality in which the mountain hut is located
	 * @return the mountain hut
	 * @throws HutException if the hut already exists
	 */
	public MountainHut createMountainHut(String name, String category, 
											  Integer bedsNumber, Municipality municipality) throws HutException {
		return createMountainHut(name, null, category, bedsNumber, municipality);
	}

	/**
	 * Create a new mountain hut.
	 * Duplicates must be detected by comparing the mountain hut names.
	 * 
	 * @param name
	 *            the mountain hut name
	 * @param altitude
	 *            the mountain hut altitude
	 * @param category
	 *            the mountain hut category
	 * @param bedsNumber
	 *            the number of beds in the mountain hut
	 * @param municipality
	 *            the municipality in which the mountain hut is located
	 * @return a mountain hut
	 * @throws HutException if the hut already exists
	 */
	public MountainHut createMountainHut(String name, Integer altitude, String category, 
											  Integer bedsNumber, Municipality municipality) throws HutException {
		if (huts.containsKey(name)){
			throw new HutException("Duplicate MountainHut");
		}
		MountainHut hut = new MountainHut(name, Optional.ofNullable(altitude), category, bedsNumber, municipality);
		huts.put (name, hut);
		return hut;
	}

	/**
	 * Creates a new region and loads its data from a file.
	 * 
	 * The file must be a CSV file and it must contain the following fields:
	 * <ul>
	 * <li>{@code "Province"},
	 * <li>{@code "Municipality"},
	 * <li>{@code "MunicipalityAltitude"},
	 * <li>{@code "Name"},
	 * <li>{@code "Altitude"},
	 * <li>{@code "Category"},
	 * <li>{@code "BedsNumber"}
	 * </ul>
	 * 
	 * The fields are separated by a semicolon (';'). The field {@code "Altitude"}
	 * may be empty.
	 * 
	 * @param name
	 *            the name of the region
	 * @param file
	 *            the path of the file
	 */
	public static Region fromFile(String name, String file) throws IOException {
		Objects.requireNonNull(name);
		Objects.requireNonNull(file);

		Region region = new Region (name);
		String line;
		Path path = Path.of(file);
		Municipality m = null;
		try (BufferedReader reader = Files.newBufferedReader(path)){
			reader.readLine();
			while ((line = reader.readLine()) != null){
				String[] parse = line.strip().split(";");
				//Province;Municipality;MunicipalityAltitude;Name;Altitude;Category;BedsNumber
				String province = parse[0];
				String mName = parse[1];
				String mAlt = parse[2];
				String hutName = parse[3];
				String hutAlt = parse[4];
				String hutCat = parse[5];
				String hutBNum = parse[6];
				if (!region.municipalities.containsKey(mName)){
					try {
						m = region.createMunicipality(mName, province, Integer.valueOf(mAlt));
					} catch (HutException e) {
						e.printStackTrace();
					}
				}
				else{
					m = region.municipalities.get(mName);
				}
				if (hutAlt.equals("")){
					try {
						region.createMountainHut(hutName, hutCat, Integer.valueOf(hutBNum), m);
					} catch (HutException e){
						e.printStackTrace();
					}
				}
				else{
					try {
						region.createMountainHut(hutName, Integer.valueOf(hutAlt), hutCat, Integer.valueOf(hutBNum), m);
					} catch (HutException e){
						e.printStackTrace();
					}
				}
			}
		} catch (IOException e){
			e.printStackTrace();
		}
		return region;
	}

	/**
	 * Count the number of municipalities with at least a mountain hut per each
	 * province.
	 * 
	 * @return a map with the province as key and the number of municipalities as
	 *         value
	 */
	public Map<String, Long> countMunicipalitiesPerProvince() {
		return getMunicipalities().stream().
		collect(Collectors.groupingBy(Municipality::getProvince, Collectors.counting()));
	}

	/**
	 * Count the number of mountain huts per each municipality within each province.
	 * 
	 * @return a map with the province as key and, as value, a map with the
	 *         municipality as key and the number of mountain huts as value
	 */
	public Map<String, Map<String, Long>> countMountainHutsPerMunicipalityPerProvince() {
		return getMountainHuts().stream().
		collect(Collectors.groupingBy(h-> h.getMunicipality().getProvince(), 
		Collectors.groupingBy(h -> h.getMunicipality().getName(), Collectors.counting())));
	}

	/**
	 * Create the ranges given their textual representation in the format
	 * "[minValue]-[maxValue]".
	 * 
	 * @param ranges
	 *            an array of textual ranges
	 */
	public void setAltitudeRanges(String... ranges) throws IllegalArgumentException{
		for (String s : ranges){
			String[] parse = s.strip().split("-");
			Integer start;
			Integer end;
			try {
				start = Integer.valueOf(parse[0]);
				end = Integer.valueOf(parse[1]);
			} catch (NumberFormatException e){
				throw new IllegalArgumentException();
			}
			if (end <= start){
				throw new IllegalArgumentException();
			}
			this.ranges.add(new Range (start, end));
		}
	}

	/**
	 * Return the textual representation in the format "[minValue]-[maxValue]" of
	 * the range including the given altitude or return the default range "0-INF".
	 * 
	 * @param altitude
	 *            the geographical altitude
	 * @return a string representing the range
	 */
	public String getAltitudeRange(Integer altitude) {
		for (Range r : ranges){
			if (altitude > r.start() && altitude <= r.end()){
				return r.start().toString() + "-" + r.end().toString();
			}
		}
		return "0-INF";
	}

	/**
	 * Count the number of mountain huts per altitude range. If the altitude of the
	 * mountain hut is not available, use the altitude of its municipality.
	 * 
	 * @return a map with the altitude range as key and the number of mountain huts
	 *         as value
	 */
	public Map<String, Long> countMountainHutsPerAltitudeRange() {
		return getMountainHuts().stream().collect(Collectors.groupingBy
				(hut -> getAltitudeRange(hut.getAltitude().orElse
				(hut.getMunicipality().getAltitude())), Collectors.counting()));
	}

	/**
	 * Compute the total number of beds available in the mountain huts per each
	 * province.
	 * 
	 * @return a map with the province as key and the total number of beds as value
	 */
	public Map<String, Integer> totalBedsNumberPerProvince() {
		return getMountainHuts().stream().
				collect(Collectors.groupingBy(hut -> hut.getMunicipality().getProvince(),
				Collectors.summingInt(hut -> hut.getBedsNumber())));
	}

	/**
	 * Compute the maximum number of beds available in a single mountain hut per
	 * altitude range. If the altitude of the mountain hut is not available, use the
	 * altitude of its municipality.
	 * 
	 * @return a map with the altitude range as key and the maximum number of beds
	 *         as value
	 */
	public Map<String, Optional<Integer>> maximumBedsNumberPerAltitudeRange() {
		return getMountainHuts().stream().collect
				(Collectors.groupingBy(hut -> getAltitudeRange
				(hut.getAltitude().orElse(hut.getMunicipality().getAltitude())), 
				Collectors.mapping(hut -> hut.getBedsNumber(), 
				Collectors.maxBy((n1, n2) -> n1.compareTo(n2)))));
	}

	/**
	 * Compute the municipality names per number of mountain huts in a municipality.
	 * The lists of municipality names must be in alphabetical order.
	 * 
	 * @return a map with the number of mountain huts in a municipality as key and a
	 *         list of municipality names as value
	 */
	public Map<Long, List<String>> municipalityNamesPerCountOfMountainHuts() {
		Map<String, Long> munHuts = getMountainHuts().stream().
									collect(Collectors.groupingBy
									(hut -> hut.getMunicipality().getName(), Collectors.counting()));

		return munHuts.entrySet().stream().
				sorted(Map.Entry.comparingByKey()).
				collect(Collectors.groupingBy(e -> e.getValue(), 
				Collectors.mapping(x -> x.getKey(), Collectors.toList())));
	}

}
