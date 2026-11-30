package com.sweetpotato.anywherewithyou.road.model;

public enum RoadType {
  MOTORWAY, TRUNK, PRIMARY, SECONDARY, TERTIARY, UNCLASSIFIED, RESIDENTIAL, SERVICE, PEDESTRIAN, OTHER;

  public int importance() {
    return switch (this) {
      case MOTORWAY -> 1;
      case TRUNK -> 2;
      case PRIMARY -> 3;
      case SECONDARY -> 4;
      case TERTIARY -> 5;
      case UNCLASSIFIED -> 6;
      case RESIDENTIAL -> 7;
      case SERVICE -> 8;
      case PEDESTRIAN -> 9;
      case OTHER -> 10;
    };
  }
}
