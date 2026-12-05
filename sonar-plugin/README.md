# How to use findbugs-slf4j with SonarQube

This module is built against SonarQube plugin API 14.3 and SonarJava 9, so it no longer runs on SonarQube 7.9. Put `sonar-findbugs-slf4j-plugin-*.jar` in `${SONAR_HOME}/extensions/plugin` of a current SonarQube, then restart. You also need [sonar-findbugs 3.11](https://github.com/spotbugs/sonar-findbugs/releases/tag/3.11.0) or later.
