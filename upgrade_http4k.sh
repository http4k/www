#!/bin/bash
set -e

NEW_VERSION=${1:?usage: $0 <version>}

case "$NEW_VERSION" in
  *-ee) KEY=http4k-ee ;;
  *-lts) KEY=http4k-lts ;;
  *) KEY=http4k ;;
esac

echo "Setting ${KEY} to ${NEW_VERSION}"

sed -i.bak -E "s/^( +${KEY}: ).*/\1\"${NEW_VERSION}\"/" src/website/config.yaml
rm src/website/config.yaml.bak

if [ "$KEY" = "http4k-ee" ]; then
  sed -i.bak -E "s/^http4k_version=.*/http4k_version=${NEW_VERSION}/" gradle.properties
  rm gradle.properties.bak
fi
