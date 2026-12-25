# Running Playwright Java tests on HyperExecute

This project uses Maven, JUnit 4, and Playwright Java. The scenario tests
connect to the TestMu AI Playwright grid through a WebSocket; HyperExecute
distributes the test runs across workers.

## Prerequisites

- A TestMu AI account with HyperExecute and browser-grid access.
- Your account username and access key, available from your
  [account settings](https://accounts.lambdatest.com/security/username-accesskey).
- The [HyperExecute CLI](https://www.testmuai.com/support/docs/hyperexecute-cli-run-tests-on-hyperexecute-grid/)
  for the operating system where you submit the job. Download the
  [Windows](https://downloads.lambdatest.com/hyperexecute/windows/hyperexecute.exe),
  [Linux](https://downloads.lambdatest.com/hyperexecute/linux/hyperexecute), or
  [macOS](https://downloads.lambdatest.com/hyperexecute/darwin/hyperexecute) binary.
- Worker access to Maven Central, npm, and the TestMu AI grid. The YAML `pre`
  steps install dependencies on the workers; the Windows autosplit configuration
  requests Java 21.

Run the commands below from the project directory containing `pom.xml`. The
examples assume the CLI binary is in that directory. On Linux or macOS, make
the downloaded binary executable with `chmod u+x ./hyperexecute`.

## Configure credentials

Set `LT_USERNAME` and `LT_ACCESS_KEY` in the environment used to launch the
CLI. Use your actual values in place of the placeholders, or supply them through
your CI secret manager.

PowerShell:

```powershell
$env:LT_USERNAME = "<username>"
$env:LT_ACCESS_KEY = "<access-key>"
```

Linux or macOS shell:

```bash
export LT_USERNAME="<username>"
export LT_ACCESS_KEY="<access-key>"
```

The test code in [LTCapability.java](src/test/java/Testcases/LTCapability.java)
also reads these names on the worker. Ensure they are available to the job
using your HyperExecute account's credential or secret configuration; setting
them only on the submitting machine is not proof that they reached the worker.
If they are absent, the code uses placeholder strings and the browser
connection will not authenticate. Do not commit credentials to the repository
or print them in logs.

## Choose a configuration

| Worker OS | Strategy | Configuration |
| --- | --- | --- |
| Linux | Matrix: one task per listed class | [Linux matrix](yaml/linux/junit_hyperexecute_matrix_sample.yaml) |
| Windows | Matrix: one task per listed class | [Windows matrix](yaml/win/junit_hyperexecute_matrix_sample.yaml) |
| Windows | Autosplit: discover and distribute tests | [Windows autosplit](yaml/win/junit_hyperexecute_autosplit_sample.yaml) |
| Linux | Autosplit | [Linux autosplit](yaml/linux/junit_hyperexecute_autosplit_sample.yaml) |
| macOS | Matrix or autosplit | [macOS matrix](yaml/mac/junit_hyperexecute_matrix_sample.yaml), [macOS autosplit](yaml/mac/junit_hyperexecute_autosplit_sample.yaml) |

The matrix configurations explicitly list class names. For the scenario suite,
use `Scenario1Test`, `Scenario2Test`, and `Scenario3Test`; spelling and case
must match the Java classes. Update the list when adding or selecting tests.
The macOS matrix sample still lists `SampleTest1` and `SampleTest2`, so replace
those names before using it. Its Playwright npm version, and that of the macOS
autosplit sample, should also be updated to match the Java version in
[pom.xml](pom.xml), currently `1.49.0`.

The Linux and macOS autosplit samples discover files containing `@Test`; review
their discovery output before running, since that can include helper or fixture
classes rather than just the three scenario classes. Windows autosplit discovers
`Scenario*Test.java` files. Adjust discovery if your naming convention changes.

The YAML `runson` value selects the HyperExecute **worker** OS. The remote
browser platform is separately set to `Windows 10` in
[LTCapability.java](src/test/java/Testcases/LTCapability.java); changing
`runson` or `TARGET_OS` alone does not change that browser capability.

## Submit a job

From PowerShell on Windows, for example:

```powershell
.\hyperexecute.exe --config yaml\win\junit_hyperexecute_autosplit_sample.yaml
```

From Linux or macOS, for example, to run the Linux matrix:

```bash
./hyperexecute --config yaml/linux/junit_hyperexecute_matrix_sample.yaml
```

The CLI host and worker OS can differ: choose a CLI binary for your local host
and a YAML file for the desired worker. Replace the configuration path with
another file from the table as needed. Monitor the job in the CLI and the
HyperExecute dashboard; open an individual task's logs to see Maven output.

To run one scenario with a matrix configuration, set its `matrix.classname`
list to just that class before submitting. `concurrency` controls the maximum
number of concurrent workers; `retryOnFailure` and `maxRetries` control
HyperExecute retries.

## Results and troubleshooting

- The matrix configurations and Linux/macOS autosplit samples upload
  `target/surefire-reports/**`. View the job artifacts and task logs in the
  HyperExecute dashboard. The Windows autosplit sample does not currently
  configure artifact upload; add `uploadArtefacts` if reports are needed.
- **No tests to run:** Check the selected task's Maven command and class name,
  including capitalization. For autosplit, check the discovery log contains
  test names rather than a command or unrelated files. The Windows autosplit
  sample uses `-DfailIfNoTests=true` to make an empty selection fail.
- **`Get-ChildItem` is not recognized:** It is a PowerShell command, not a
  `cmd.exe` command. Use the explicit PowerShell invocation in the Windows
  autosplit configuration.
- **CDP grid setup returns HTTP 500:** The Windows autosplit `pre` step installs
  the npm Playwright package matching the Java dependency. Check the `pre` log
  and matching versions, then retry. If the grid still returns HTTP 500,
  contact TestMu support with the job ID and sanitized logs.
- **Authentication or connection failure:** Confirm worker credentials, grid
  access, and network connectivity. Never share access keys or full capability
  URLs in support requests.
