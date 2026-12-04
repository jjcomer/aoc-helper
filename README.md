# aoc-helper

A ready-to-use repo for solving [Advent of Code](https://adventofcode.com) puzzles in Clojure with [babashka](https://babashka.org/).

All the logic lives in the [aoc-clj-elf](https://github.com/jjcomer/aoc-clj-elf) library. This repo is just a starting point: a `bb.edn` with a single `aoc` task, a `.gitignore`, and an empty `src/` for your solutions. Upgrading is a one-line version bump in `bb.edn`.

It will help you:

* Pull puzzle input from AoC (and store it on disk)
* Generate solution files
* Run the tests in your solutions
* Run your solutions against your input, and time them

## Getting Started

1. Install [babashka](https://github.com/babashka/babashka#installation) (on macOS: `brew install babashka`)
2. Click **Use this template** on GitHub (or clone this repo, delete `.git` and run `git init`)
3. Store your AoC session cookie (see [how to find it](https://github.com/jjcomer/aoc-clj-elf#authentication)):

   ```shell
   $ bb aoc auth :session <SESSION TOKEN>
   ```

4. Start solving:

   ```shell
   $ bb aoc new      # creates src/y<YEAR>/d<DAY>.clj for today's puzzle
   $ bb aoc test     # runs the tests in your solution
   $ bb aoc solve    # downloads your input if needed, then runs parts 1 and 2
   ```

   Stuck? Wrap any expression in `dbg` and run `bb aoc solve --debug` to see its value. See [Debugging](https://github.com/jjcomer/aoc-clj-elf#debugging).

Every puzzle command takes `:year <YEAR>` and `:day <DAY>`, and defaults to today's puzzle during the event. Run `bb aoc help` to see all commands, or `bb aoc <command> :help` for a command's options.

Don't want the extra libraries below? You can skip this template entirely and set up any empty folder with:

```shell
$ bb -Sdeps '{:deps {io.github.jjcomer/aoc-clj-elf {:mvn/version "0.4.0"}}}' -m aoc-clj-elf.core init
```

See the [aoc-clj-elf README](https://github.com/jjcomer/aoc-clj-elf#readme) for the full docs, including identifying yourself to AoC, fixing SSL errors behind a corporate proxy, and customising the solution template.

## What's in the box

* `bb.edn`: the aoc-clj-elf dependency, a single `aoc` task that runs every command, and a few libraries that come in handy for AoC ([loom](https://github.com/aysylu/loom) graphs, [priority-map](https://github.com/clojure/data.priority-map), [core.memoize](https://github.com/clojure/core.memoize), [math.numeric-tower](https://github.com/clojure/math.numeric-tower), [ordered](https://github.com/clj-commons/ordered)). Add or remove dependencies in `:deps` as you like.
* `.gitignore`: keeps `auth.edn` (your session token) and `input/` (AoC asks that inputs not be shared) out of git.
* `src/`: your solutions go here.

## Upgrading

Bump the `io.github.jjcomer/aoc-clj-elf` version in `bb.edn`. New commands come with the library, so the `aoc` task never needs changing. Check the [releases](https://github.com/jjcomer/aoc-clj-elf/releases) for what's changed.

### Coming from the one-task-per-command `bb.edn`

If your `bb.edn` has separate `get`, `new`, `solve`, `test` and `auth` tasks, it keeps working. To switch to the single task, replace your `:tasks` with the `aoc` task from this repo's `bb.edn`, and run commands as `bb aoc solve` instead of `bb solve`.

### Coming from the old script-based version

Earlier versions of this repo kept the scripts in `script/`. To switch an existing repo over:

1. Replace your `bb.edn` with the one in this repo (keeping any extra `:deps` you added)
2. Delete the `script/` directory
3. If you customised `script/solution_template.clj`, move it to `solution.template` in the root of your repo

Your `auth.edn`, `input/` and solutions keep working as they are.

## Changelog

### 2026-12-04 (0.4.0)
* Uses [aoc-clj-elf](https://github.com/jjcomer/aoc-clj-elf) 0.4.0, which adds the `dbg` debug macro (`bb aoc solve --debug`)

### 2026-12-04 (later)
* Uses [aoc-clj-elf](https://github.com/jjcomer/aoc-clj-elf) 0.3.0: `bb.edn` now has a single `aoc` task, so commands run as `bb aoc solve`, `bb aoc help`, ...

### 2026-12-04
* aoc-helper is now a thin template over [aoc-clj-elf](https://github.com/jjcomer/aoc-clj-elf) 0.2.0; the scripts have moved into the library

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
* Added `.tool-versions` file to help choose a compatible jvm
