# Performance testing

The Apache JMeter 5.6.3 plan calls the Java appointment service in process. The Groovy sampler is under development and currently raises a placeholder exception.

## Local setup

Install JMeter and add its `bin` directory to your PATH. Open `Clinic.jmx` in JMeter to edit the sampler.

For a single iteration, run these commands from the repository root using Bash or Git Bash.

```sh
mvn clean compile
jmeter -n -t performance/Clinic.jmx "-Juser.classpath=$PWD/target/classes" -Jusers=1 -Jloops=1 -Jramp=0 -l target/smoke.jtl
```

The default plan uses four users, a two-second ramp-up and 250 iterations per user. Once the sampler is implemented, run `bash collect.sh jmeter` to generate the [performance report](../evidence/README.md).
