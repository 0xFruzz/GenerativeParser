# GenerativeParser

Token-driven binary protocol where the **token controls how data is packed**, not the data itself.
A server and a client that share a `Token` (any random string) can exchange records as scrambled
hex streams; without the token the same bytes look like noise.

## Idea

Schema (set of field names) is agreed between sides out of band. A `Token` is just any random
string — both sides have it. From the token the algorithm derives two independent xoshiro256\*\*
streams: one for an **XOR keystream**, one for a **byte permutation**. The data is packed into
linear bytes (`[2-byte BE length][UTF-8 value]` per field), XOR'd, permuted, and hex-encoded.
Decoder runs the inverse with the same token.

```
record ──serialize──▶ linear bytes ──⊕ keystream──▶ ──permute positions──▶ ──hex──▶ wire
wire   ◀──hex◀── ──permute⁻¹──▶ ──⊕ keystream──▶ ──parse──▶ record
```

## Quick start

```bash
./gradlew test
./gradlew compileJava
java -cp build/classes/java/main ru.fruzz.sample.Sample
```

### Minimal usage

```java
Schema schema = Schema.of("Username", "Role", "Password", "UID", "Email", "Date");
Token token = Token.of("random_token_asldpsalodasodpasodp_crashdami_dalbaeb");

FieldStreamSerializer serializer = new FieldStreamSerializer();
MutationStrategy mutation = new XorPermuteHexMutation(
        new Xoshiro256XorMaskStrategy(),
        new Xoshiro256PermutationStrategy(),
        new HexCodec());

Encoder server = new GenerativeEncoder(mutation, serializer);
Decoder client = new GenerativeDecoder(mutation, serializer);

DataRecord record = DataRecord.builder()
        .put("Username", "Fruzz")
        .put("Role", "Admin")
        .put("Password", "dyrka")
        .put("UID", "2123")
        .put("Email", "fuckmail@fruzz.space")
        .put("Date", "849231946")
        .build();

String wire = server.encode(schema, token, record);
// → "1e8c771572a23a165a71e0..." (lowercase hex)

DataRecord back = client.decode(schema, token, wire);
// → record (identical)
```

## Algorithm spec

| Step | What                                                                                                       |
|------|------------------------------------------------------------------------------------------------------------|
| 1    | Pack each field as `[2 bytes big-endian uint16 length][UTF-8 bytes]`, concatenated in schema order        |
| 2    | XOR every byte with a keystream from xoshiro256\*\* seeded from the token + salt `0x584F525354524D5F`    |
| 3    | Shuffle byte positions with Fisher-Yates on a second xoshiro256\*\* seeded with salt `0x5045524D53454544` |
| 4    | Hex-encode the resulting bytes (lowercase) → wire string                                                  |

Token-to-state derivation: FNV-1a 64 over the token's UTF-8 bytes (XOR'd with the purpose salt
upfront), then four iterations of SplitMix64 to fill xoshiro256\*\*'s 256-bit state.

Decoder is **fully lenient** — wrong token, truncated stream, non-hex characters never throw.
You always get a `DataRecord` of the right shape; with a wrong token its values are byte
garbage of the correct lengths.

## Build

- Java 17 toolchain
- Lobok (lombok) 1.18.34
- JUnit 5 (BOM 6.0.0)

## Tests

```bash
./gradlew test
```

Round-trip, wrong-token tolerance, hex codec, byte serializer, PRNG determinism + bijection,
XOR-mask entropy, mutation pipeline.
