package mountainhuts;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.toMap;
import static java.util.stream.Collectors.summingInt;
import static java.util.stream.Collectors.flatMapping;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.collectingAndThen;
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
	private List<AltitudeRange> altitudeRanges;
	private final Map<String,Municipality> municipalities;
	private final Map<String,MountainHut> mountainHuts;

	/**
	 * Create a region with the given name.
	 * 
	 * @param name
	 *            the name of the region
	 */
	public Region(String name) {
		this.name = name;
		altitudeRanges = new LinkedList<>();
		municipalities = new HashMap<>();
		mountainHuts = new HashMap<>();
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
	 * Create the ranges given their textual representation in the format
	 * "[minValue]-[maxValue]".
	 * 
	 * @param ranges
	 *            an array of textual ranges
	 */
	public void setAltitudeRanges(String... ranges) {
		// to be implemented
		altitudeRanges = new LinkedList<>();
		for(String range:ranges) {
			altitudeRanges.add(new AltitudeRange(range));
		}
		altitudeRanges.sort(Comparator.naturalOrder());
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
		return altitudeRanges.stream()
		.filter(r -> r.contains(altitude))
		.findFirst()
		.orElse(AltitudeRange.DEFAULT).toString();

		
		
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
		return Collections.unmodifiableCollection(mountainHuts.values());
	}

	/**
	 * Create a new municipality if it is not already available or find it.
	 * Duplicates must be detected by comparing the municipality names.
	 * 
	 * @param name
	 *            the municipality name
	 * @param province
	 *            the municipality province
	 * @param altitude
	 *            the municipality altitude
	 * @return the municipality
	 */
	public Municipality createOrGetMunicipality(String name, String province, Integer altitude) {
		return municipalities.computeIfAbsent(name, 
			n -> new Municipality(name,province,altitude));
	}

	/**
	 * Create a new mountain hut if it is not already available or find it.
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
	 */
	public MountainHut createOrGetMountainHut(String name, String category, 
											  Integer bedsNumber, Municipality municipality) {
		return createOrGetMountainHut(name, null, category, bedsNumber, municipality);
		
	}

	/**
	 * Create a new mountain hut if it is not already available or find it.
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
	 */
	public MountainHut createOrGetMountainHut(String name, Integer altitude, String category, 
											  Integer bedsNumber, Municipality municipality) {
return mountainHuts.computeIfAbsent(name,
			n->new MountainHut(name,altitude,category,bedsNumber,municipality));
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
	public static Region fromFile(String name, String file) {
		Objects.requireNonNull(name);
		Objects.requireNonNull(file);
		Region r = new Region(name);
		List<String> lines = Region.readData(file);
		if(lines == null ) return null;
		String[] headers = lines.get(0).split(";");
		lines.stream()
		.skip(1)
		.map(row -> {
			String[] cells = row.split(";");
			Map<String,String> rowData = new HashMap<>();
			for(int i =0; i<cells.length; ++i){
				rowData.put(headers[i], cells[i]);
			}
			return rowData;
		})
		.forEach(rowData -> {
			String municipalityName = rowData.get(Municipality.MUNICIPALITY_NAME);
			Municipality municipality = r.municipalities
			.computeIfAbsent(municipalityName,
				n -> new Municipality(rowData)
			);

			MountainHut hut = new MountainHut(rowData, municipality);
			r.mountainHuts.put(hut.getName(), hut);
		});
		return r;
	}

	/**
	 * Reads the lines of a text file.
	 *
	 * @param file path of the file
	 * @return a list with one element per line
	 */
	public static List<String> readData(String file) {
		try (BufferedReader in = new BufferedReader(new FileReader(file))) {
			return in.lines().toList();
		} catch (IOException e) {
			System.err.println(e.getMessage());
			return new ArrayList<>();
		}
	}

	/**
	 * Count the number of municipalities with at least a mountain hut per each
	 * province.
	 * 
	 * @return a map with the province as key and the number of municipalities as
	 *         value
	 */
	public Map<String, Long> countMunicipalitiesPerProvince() {
		Map<String, Long> out = new HashMap<>();
		out = municipalities.values().stream()
		.filter(Municipality::hasAnyHut)
		.collect(groupingBy(Municipality::getProvince, counting() )); 
		return out;
	}

	/**
	 * Count the number of mountain huts per each municipality within each province.
	 * 
	 * @return a map with the province as key and, as value, a map with the
	 *         municipality as key and the number of mountain huts as value
	 */
	public Map<String, Map<String, Long>> countMountainHutsPerMunicipalityPerProvince() {
		Map<String, Map<String, Long>> out=new HashMap<>();
		out = municipalities.values().stream()
		.collect(groupingBy(Municipality::getProvince,
			toMap(Municipality::getName,
		m -> m.huts().count())));
		return out;
	}

	/**
	 * Count the number of mountain huts per altitude range. If the altitude of the
	 * mountain hut is not available, use the altitude of its municipality.
	 * 
	 * @return a map with the altitude range as key and the number of mountain huts
	 *         as value
	 */
	public Map<String, Long> countMountainHutsPerAltitudeRange() {
		Map<String, Long> out = new HashMap<>();
		out = altitudeRanges.stream()
		.collect(toMap(AltitudeRange::toString,
	ar -> mountainHuts.values().stream()
			.map(h -> h.getAltitude()
	.orElseGet(h.getMunicipality()::getAltitude))
	.filter(ar::contains)
	.count()));
	return out;


	}

	/**
	 * Compute the total number of beds available in the mountain huts per each
	 * province.
	 * 
	 * @return a map with the province as key and the total number of beds as value
	 */
	public Map<String, Integer> totalBedsNumberPerProvince() {
		Map<String, Integer> out = new HashMap<>();

		out = municipalities.values().stream()
			.collect(groupingBy(Municipality::getProvince,
				flatMapping(Municipality::huts,
					summingInt(MountainHut::getBedsNumber)
				)
			));
		
		
		return out;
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
		Map<String, Optional<Integer>> out = new HashMap<>();
		out = altitudeRanges.stream().collect(toMap(AltitudeRange::toString,
			ar -> mountainHuts.values().stream()
			.filter(h->ar.contains(h.getAltitude().orElseGet(h.getMunicipality()::getAltitude)))
			.map(MountainHut::getBedsNumber).max(Comparator.naturalOrder()))
		);
		return out;
	}

	/**
	 * Compute the municipality names per number of mountain huts in a municipality.
	 * The lists of municipality names must be in alphabetical order.
	 * 
	 * @return a map with the number of mountain huts in a municipality as key and a
	 *         list of municipality names as value
	 */
	public Map<Long, List<String>> municipalityNamesPerCountOfMountainHuts() {
		 
		Map<Long, List<String>> out = new HashMap<>();
		out = mountainHuts.values().stream()
		.map(m -> m.getMunicipality().getName())
		.collect(collectingAndThen(groupingBy(s -> s, 
			TreeMap::new,
			counting()),
			map -> map.entrySet().stream().collect(groupingBy(Map.Entry::getValue,
				mapping(Map.Entry::getKey,
					toList())
				)
			))
		);
		return out;
	}

}
