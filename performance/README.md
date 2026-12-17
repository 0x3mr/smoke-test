# JMeter 5.6.3

Open Clinic.jmx in JMeter. Replace the deliberate exception in the Groovy sampler with the service workload and success assertions. The starter stops on an error so an empty workflow cannot pass. Before measuring, choose how to handle errors and document the choice.

Compile with `mvn clean test`. From the project root, check one sample first.

```sh
jmeter -n -t performance/Clinic.jmx "-Juser.classpath=$PWD/target/classes" -Jusers=1 -Jloops=1 -Jramp=0 -l smoke.jtl
```

After confirming success, use fresh output paths for the measured run.

```sh
mkdir -p evidence/jmeter
jmeter -n -t performance/Clinic.jmx "-Juser.classpath=$PWD/target/classes" -l evidence/jmeter/results.jtl -e -o evidence/jmeter/dashboard
```

Defaults are four users, two seconds of ramp-up and 250 iterations each. Check the actual sample count and errors before interpreting the dashboard.
