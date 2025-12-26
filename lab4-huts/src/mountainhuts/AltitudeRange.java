package mountainhuts;

public class AltitudeRange implements Comparable<AltitudeRange>{

  private final int minValue;
  private final int maxValue;

  static final AltitudeRange DEFAULT = new AltitudeRange("0-"+Integer.MAX_VALUE);

  AltitudeRange(String range) throws IllegalArgumentException {
    String[] values = range.split("-");
    if(values.length!=2) throw new IllegalArgumentException("Range must be in the correct format");
  try{
  minValue = Integer.parseInt(values[0]);
  maxValue = Integer.parseInt(values[1]);
  if(minValue>maxValue) throw new IllegalArgumentException("range should have a certain min value");
  }catch(NumberFormatException nfe){
    throw new IllegalArgumentException("Cannot parse range limits",nfe);
  
  }

}
public boolean contains ( int altitude) {
    return minValue < altitude && altitude<=maxValue;

}

@Override
public String toString() {
    return minValue + "-" + (maxValue == Integer.MAX_VALUE?"INF":maxValue);
}

@Override
public int compareTo(AltitudeRange o){
    return this.minValue - o.minValue;
}

@Override
public boolean equals(Object o){
    if (o instanceof AltitudeRange other){
        return this.minValue == other.minValue;
    }
    return false;
}

@Override
public int hashCode(){
    return minValue;
}






}
