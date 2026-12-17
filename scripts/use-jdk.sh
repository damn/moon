# Source from a repo script after ROOT is set.
# Points JAVA_HOME at vendor/jdk when scripts/install-jdk.sh has been run.
if [[ -x "$ROOT/vendor/jdk/bin/java" ]]; then
  export JAVA_HOME="$ROOT/vendor/jdk"
  export JAVA_CMD="$JAVA_HOME/bin/java"
  export PATH="$JAVA_HOME/bin:$PATH"
fi
