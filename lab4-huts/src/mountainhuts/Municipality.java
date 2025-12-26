package mountainhuts;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Class representing a municipality that hosts a mountain hut.
 * It is a data class with getters for name, province, and altitude
 * 
 */
public class Municipality {
	static final String MUNICIPALITY_ALTITUDE = "MunicipalityAltitude";
	static final String PROVINCE_NAME = "Province";
	static final String MUNICIPALITY_NAME = "Municipality";


	private final String name;
	private final String province;
	private final Integer altitude;


	private final Collection<MountainHut> huts = new ArrayList<>();
	public Municipality(String name, String province, Integer altitude) {
	

	this.name = name;
	this.province=province;
	this.altitude=altitude;
	}

	Municipality(Map<String,String> rowData) {
		this.name = rowData.get(MUNICIPALITY_NAME);
		this.province = rowData.get(PROVINCE_NAME);
		this.altitude = Integer.valueOf(rowData.get(MUNICIPALITY_ALTITUDE));
	}

	boolean hasAnyHut(){
		return !huts.isEmpty();
	}

	public String getName() {
		return name;
	}

	public String getProvince() {
		return province;
	}

	public Integer getAltitude() {
		return altitude;
	}

	Stream<MountainHut> huts() {
		return huts.stream(); 
	}

	void addHut(MountainHut mountainHut) {
		huts.add(mountainHut);
	}

}
