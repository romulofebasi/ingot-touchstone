# Touchstone

The reference package for [Ingot](https://github.com/romulofebasi/ingot): a tiny Java library
for gold fineness and karats. Ingot's quick start and its end-to-end checks depend on it, so
anyone can try Ingot against a real public repository with real signed tags.

A touchstone is the dark stone assayers used to test the purity of gold.

## Use it

```toml
# ingot.toml
[dependencies]
"github.com/romulofebasi/ingot-touchstone" = "1.0.0"
```

```java
import br.com.febasi.touchstone.Fineness;
import java.math.BigDecimal;

Fineness gold = Fineness.parse("18K");
gold.perMille();       // 750
gold.hallmark();       // "750"
Fineness.ofPerMille(585).karatHallmark(); // "14K"
gold.fineGold(new BigDecimal("10"));      // 7.5 (since 1.1.0)
```

Then `ingot run`, `./gradlew build` or `mvn verify`, as
[Ingot's first-use guide](https://github.com/romulofebasi/ingot/blob/main/docs/first-use.md)
shows. Java 25, no dependencies, module `br.com.febasi.touchstone`.

## What it does

`Fineness` is a value from 0 to 1000 parts per thousand (per mille). It converts to and from
karats, writes and reads hallmarks (`"750"`, `"18K"`), and rejects anything out of range or
malformed with an `IllegalArgumentException` that says why.

The karat convention is arithmetic: 24K is 1000 per mille, and karats convert with
`karats * 1000 / 24`, rounded half up, so 18K is 750 and 14K is 583. The commercial marks
"999.9" and "999" both round to 24K; legal standards such as 585 for 14K are plain per mille
values.

## Releases and signatures

Versions are semver tags. Each tag is signed with the demo SSH key below, kept only for this
repository (it is not the Febasi release key), and its message names the package with the line
`ingot-package: github.com/romulofebasi/ingot-touchstone`, so a trust policy can bind the
signature to the package:

```text
ssh-ed25519 AAAAC3NzaC1lZDI1NTE5AAAAIO00KklAZwi2Mt0DJdSqsLvJ/S9i0O/xzWXV+Q7SQLHl ingot-touchstone release
SHA256:mm0q+/0bzBbVYroqF6t7qk9pJzINqLneZNUYmteUGvc
```

```toml
# ingot.toml of a consumer
[trust]
mode = "require"

[trust-signers]
touchstone = { ssh = "ssh-ed25519 AAAAC3NzaC1lZDI1NTE5AAAAIO00KklAZwi2Mt0DJdSqsLvJ/S9i0O/xzWXV+Q7SQLHl ingot-touchstone release" }

[trust-packages]
"github.com/romulofebasi/ingot-touchstone" = { signers = ["touchstone"], bind = "message" }
```

The API stays small and stable. The latest release is always one minor version ahead of
1.0.0, so `ingot outdated` has something to show in Ingot's examples. Why this package exists:
[ADR-0030](https://github.com/romulofebasi/ingot/blob/main/docs/adr/0030-public-reference-package.md).

## Develop

```console
$ ingot test
```

## License

[Apache License 2.0](LICENSE), copyright Febasi.
