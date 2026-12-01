# aoc-helper

Check out the new version of AOC-Helper which is now a library and much easier to setup: https://github.com/jjcomer/aoc-clj-elf

## Overview 
Clojure based [AOC](http://adventofcode.com) helper.

This is a set of scripts which will help you work on Advent Of Code puzzles. 

Specifically it will help you:

* Pull puzzle input from AOC (and store to disk)
* Generate solution files
* Execute tests within your solutions
* Run your solutions with the pulled input (and time your execution)

This framework also supports having multiple years together in the same repository. Your session for each year is different so you will need to add an auth for each year you want to use.

## Usage

### Requirements

Before you use this framework there is a pre-requisite of [babashka](https://babashka.org/)

On a mac you can install babashka using brew:

```shell
$ brew install babashka
```

For other installation instructions see the [official docs](https://github.com/babashka/babashka#installation)

### Setup your Repo

This repository is already setup for you to start coding. You can clone directly and then delete the `.git` folder and init a new git repo for your own usage.

### Authentication

In order to be able to pull input for your puzzles you will need to provide your AOC session cookie value from your browser.

To find it:

1. Log in to [adventofcode.com](https://adventofcode.com) in your browser
2. Open the developer tools (`Cmd+Option+I` on macOS, `F12` on Windows/Linux)
3. Go to the **Application** tab (Chrome/Edge) or **Storage** tab (Firefox), then **Cookies** → `https://adventofcode.com`
4. Copy the value of the `session` cookie

Treat this value like a password: anyone who has it can act as you on AoC.

Once you have your token, you will need to store the value for the scripts to use. This is done using the `auth` command:

```shell
$ bb auth :year <YEAR> :session <SESSION TOKEN>
```

If you don't specify a year, the script will assume the current year. You can store session tokens for multiple years within the same repo.

Session tokens are stored within the `auth.edn` file at the root of the repo. This file has already been added to the `.gitignore` file to prevent accidental check-ins, and on macOS/Linux it is made readable by your user only.

### SSL Errors and Corporate Proxies

If downloading input fails with an error like `PKIX path building failed` or `unable to find valid certification path to requested target`, something between you and adventofcode.com is presenting a certificate that babashka doesn't trust. This is usually a corporate proxy or VPN that inspects TLS traffic and re-signs it with the company's own root certificate.

**Do not work around this by turning off certificate checking.** The scripts send your session cookie with every request, and without certificate checks anyone who can intercept your traffic could read it. Instead, tell babashka to trust your company's root certificate:

1. **Export your company's root CA certificate** as a `.pem`/`.crt` file. Your IT team can usually provide it. On macOS you can also export it from Keychain Access (find it under *System* or *System Roots*, then *File → Export Items…*, choosing the `.pem` format).

2. **Create a trust store** that contains both the standard public CAs and your company's CA. `keytool` comes with any JDK:

   ```shell
   # Start from the JDK's default CA bundle so normal sites keep working
   $ cp "$(/usr/libexec/java_home)/lib/security/cacerts" ~/.java-truststore.p12   # macOS
   # (Linux: copy $JAVA_HOME/lib/security/cacerts instead)

   # Add your company's root CA
   $ keytool -importcert -noprompt \
       -alias corporate-root-ca \
       -file /path/to/corporate-root-ca.pem \
       -keystore ~/.java-truststore.p12 \
       -storepass changeit
   ```

3. **Point babashka at the trust store.** Babashka accepts Java system properties as `-D` flags, so add a wrapper to your `~/.zshrc` or `~/.bashrc`:

   ```shell
   bb () {
     command bb -Djavax.net.ssl.trustStore="$HOME/.java-truststore.p12" \
                -Djavax.net.ssl.trustStorePassword=changeit "$@"
   }
   ```

   Open a new shell (or `source` the file), then run `bb get` again.

To check whether the proxy is the cause, run `curl -v https://adventofcode.com 2>&1 | grep issuer`. If the issuer is your company rather than a public CA such as Let's Encrypt, the proxy is re-signing the traffic.

When your company's root CA is renewed, re-run the `keytool` import with the new certificate.

### Generating Solution Files

When you are ready to start solving a problem the framework can generate a starting file for you to use and which will be compatible with the included runners.

To create a new solution file execute the `new` task:

```shell
$ bb new :year <YEAR> :day <DAY>
```

This will create a new file under `src/y<YEAR>/d<DAY>.clj`

### Downloading Input

Your puzzle input can be downloaded directly from AOC. Using the `get` task you can pull any available input. With no parameters the input for today will be pulled.

```shell
$ bb get :year <YEAR> :day <DAY>
```

If the input has already been pulled, the task will not re-pull the input. If the puzzle isn't unlocked yet, or your session has expired, the task prints a message saying so.

### Testing your Solution

A `clojure.test` runner has also been included if you want to write tests against your solution. This can be a helpful way to use the samples which are provided in the puzzles each day.

All tests in the solution's namespace will be executed. The task exits with a non-zero status if any test fails. To run your tests use the `test` task.

```shell
$ bb test :year <YEAR> :day <DAY>
```

### Running your Solution

When you are ready to run your solution, the framework is ready to help with the `solve` task. This task will check for input and automatically download if missing. The input will be passed to the generator fn within your ns. The result of the generator will be passed to both the `solve-part-1` and `solve-part-2` functions. The result of both functions will be printed along with how long each took. Anything your functions print (e.g. debug output) is shown as normal. If no parameters are passed today's date will be used.

```shell
$ bb solve :year <YEAR> :day <DAY>
```

### Adding Dependencies

If your solutions need any additional dependencies you can add them to the `:deps` map within the `bb.edn`. They will be pulled automatically on the next task execution.

Currently all solutions will run within GraalVM and more specifically the babashka runtime environment. Not all features of clojure are supported. There are a number of libraries pre-included with babashka that you can make use of with no additional configuration. See the [docs](https://book.babashka.org/#libraries) for more information.

### Customizations

If you would like to change the templated solution files, the template is found at `script/solution_template.clj`

## Future Features

* ~~Allow for using JVM clojure (for more speed)~~
* Support for multiple solutions per-day
* Switch to macros for defining generators
* Switch to macros for defining solvers
* Criterion (Benchmarking) integration
* Ability to run all days sequentially
* Optionally pprint solution output
* More emojis ☃️
* Better output formatting
* Provide a filter for only running particular tests
* Add docs for connecting REPLs

## Changelog

### 2026-12-01
* Removed the insecure TLS setting; documented how to trust a corporate proxy's certificate instead
* Fixed the User-Agent header, which was not actually being sent
* Clear messages for expired sessions and puzzles that aren't unlocked yet
* Debug output from solutions is no longer captured into the timing output
* `bb test` exits non-zero when tests fail
* `auth.edn` is written readable by the owner only
* Added docs on finding the session cookie

### 2024-11-23
* Changed all execution to babashka
* Removed benchmarking as it does not work on GraalVM

### 2022-12-01
* Update User-Agent as per [request](https://www.reddit.com/r/adventofcode/comments/z9dhtd/please_include_your_contact_info_in_the_useragent/)

### 2022-11-30
* Added `bench` task using criterium to benchmark solution time
* Added section for generator logic to the solution template

### 2022-09-14
* Changed over to execute using the JVM (will add back BB execution)
* *Breaking* changed the parameters to keywords and updated documentation
* Added `.tools-version` file to help choose a compatible jvm
