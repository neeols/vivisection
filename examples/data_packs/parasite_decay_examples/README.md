Copy this folder into `config/vivisection/data_packs/` to test external parasite and preservation overrides.

This example pack demonstrates two low-risk extension points:

- `data/chestcavity/parasites/frost_mold.json`
  - overrides the shipped `chestcavity:frost_mold` definition with slower growth, earlier visibility, and a stronger detoxification penalty
- `data/chestcavity/preservation_profiles/organic_decay.json`
  - overrides the shipped `chestcavity:organic_decay` profile with a longer decay window for testing slower stage progression

Later pack folders override earlier ones lexicographically.
