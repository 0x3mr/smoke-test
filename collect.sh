#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p evidence
fresh() {
    if [[ -e "$1" ]]; then
        echo "Move $1 outside the repository before a rerun." >&2
        exit 1
    fi
}
case "${1:-}" in
    pit-baseline|pit-final)
        fresh "evidence/$1"
        mvn clean test org.pitest:pitest-maven:mutationCoverage
        test -s target/pit-reports/index.html
        cp -R target/pit-reports "evidence/$1"
        ;;
    coverage)
        fresh evidence/surefire
        fresh evidence/jacoco
        mvn clean test
        test -s target/site/jacoco/index.html
        test -s target/surefire-reports/clinic.RepositoryInteractionTest.txt
        mkdir evidence/surefire
        cp target/surefire-reports/clinic.*.txt evidence/surefire/
        cp -R target/site/jacoco evidence/jacoco
        grep 'Tests run:' evidence/surefire/*.txt
        ;;
    jmeter)
        fresh evidence/jmeter
        mvn clean compile
        mkdir -p target/load
        jmeter -n -t performance/Clinic.jmx "-Juser.classpath=$PWD/target/classes" \
            -l target/load/results.jtl -e -o target/load/dashboard
        test -s target/load/dashboard/index.html
        test -s target/load/results.jtl
        cp -R target/load evidence/jmeter
        ;;
    *)
        echo "Usage: bash collect.sh {pit-baseline|pit-final|coverage|jmeter}" >&2
        exit 2
        ;;
esac
