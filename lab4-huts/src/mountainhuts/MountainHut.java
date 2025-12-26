package mountainhuts;
import java.util.Map;
import java.util.Optional;

/**
 * Represents a mountain hut
 * 
 * It includes a name, optional altitude, category,
 * number of beds and location municipality.
 *  
 *
 */
public class MountainHut {

	private static final String HUT_BEDS = "BedsNumber";
	private static final String HUT_CATEGORY = "Category";
	private static final String HUT_ALTITUDE = "Altitude";
	private static final String HUT_NAME = "Name";


	private final String name;
	private final Integer altitude;
	private final String category;
	private final Integer bedsNumber;
	private final Municipality municipality;

	MountainHut(String name, Integer altitude, String category, Integer bedsNumber, Municipality municipality){
		this.name=name;
		this.altitude=altitude;
		this.category = category;
		this.bedsNumber=bedsNumber;
		this.municipality=municipality;
		municipality.addHut(this);
	}

	MountainHut( Map<String, String> rowData,Municipality municipality){
		this.name = rowData.get(HUT_NAME);
		String alt = rowData.get(HUT_ALTITUDE);
		if(alt.isEmpty()){
			this.altitude = null;}
			else {
				this.altitude = Integer.valueOf(alt);
		}
		this.category = rowData.get(HUT_CATEGORY);
		this.bedsNumber = Integer.parseInt(rowData.get(HUT_BEDS));
		this.municipality = null;
		municipality.addHut(this);
	}
	/**
	 * Retrieves the name of the hut
	 * @return name of the hut
	 */
	public String getName() {
		return name;
	}

	/**
	 * Retrieves altituted if available
	 * 
	 * @return optional hut altitude
	 */
	public Optional<Integer> getAltitude() {
		return Optional.ofNullable(altitude);
	}

	/**
	 * Retrieves the category of the hut
	 * @return hut category
	 */
	public String getCategory() {
		return category;
	}

	/**
	 * Retrieves the number of beds available in the hut
	 * @return number of beds
	 */
	public Integer getBedsNumber() {
		return bedsNumber;
	}

	/**
	 * Retrieves the municipality of the hut
	 * @return hut municipality
	 */
	public Municipality getMunicipality() {
		return municipality;
	}
}
