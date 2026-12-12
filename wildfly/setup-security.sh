#!/usr/bin/env bash
# Lets the application use Jakarta Security (@CustomFormAuthenticationMechanismDefinition,
# @DatabaseIdentityStoreDefinition) on WildFly.
#
# By default WildFly checks users with its own Elytron configuration. "integrated-jaspi=false"
# tells it to use the mechanism and identity store declared by the application instead.
#
# Prerequisite: WildFly started.
# Usage (only once): WILDFLY_HOME=~/Documents/servers/wildfly-42.0.0.Final ./wildfly/setup-security.sh
set -euo pipefail

: "${WILDFLY_HOME:?Set WILDFLY_HOME to the WildFly installation folder}"

"$WILDFLY_HOME/bin/jboss-cli.sh" --connect <<CLI
/subsystem=undertow/application-security-domain=other:write-attribute(name=integrated-jaspi, value=false)
reload
CLI

echo ">> Jakarta Security enabled (integrated-jaspi=false)."
