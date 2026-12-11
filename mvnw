#!/bin/sh
set -eu
MAVEN_VERSION="3.9.11"
MAVEN_CACHE="${HOME}/.m2/wrapper/dists/apache-maven-${MAVEN_VERSION}-bin"
MAVEN_HOME="${MAVEN_CACHE}/apache-maven-${MAVEN_VERSION}"
ZIP="${MAVEN_CACHE}/apache-maven-${MAVEN_VERSION}-bin.zip"
if [ ! -x "${MAVEN_HOME}/bin/mvn" ]; then
  mkdir -p "${MAVEN_CACHE}"
  if [ ! -f "${ZIP}" ]; then
    echo "Downloading Apache Maven ${MAVEN_VERSION} (first run only)..."
    if command -v curl >/dev/null 2>&1; then
      curl -fL "https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/${MAVEN_VERSION}/apache-maven-${MAVEN_VERSION}-bin.zip" -o "${ZIP}"
    elif command -v wget >/dev/null 2>&1; then
      wget "https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/${MAVEN_VERSION}/apache-maven-${MAVEN_VERSION}-bin.zip" -O "${ZIP}"
    else
      echo "Please install curl or wget to download Maven." >&2
      exit 1
    fi
  fi
  unzip -oq "${ZIP}" -d "${MAVEN_CACHE}"
fi
exec "${MAVEN_HOME}/bin/mvn" "$@"
