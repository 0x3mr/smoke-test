# Console owner · JMeter 5.6.3

Edit only Clinic.jmx in this directory. Replace the deliberate exception in the Groovy sampler with an isolated booking, confirmation and history lookup. Check the returned state. Count failures. The starter stops on error, so choose the error policy deliberately.

From the repository root, smoke-test one iteration using Bash or Git Bash.

```sh
mvn clean compile
jmeter -n -t performance/Clinic.jmx "-Juser.classpath=$PWD/target/classes" -Jusers=1 -Jloops=1 -Jramp=0 -l target/smoke.jtl
```

After one successful sample, run `bash collect.sh jmeter`. Defaults are four users, a two-second ramp and 250 loops per user. Check the actual sample count, errors, mean, p95 and throughput. Put results in section 5 of the shared Word report. Push Clinic.jmx and evidence/jmeter together.
