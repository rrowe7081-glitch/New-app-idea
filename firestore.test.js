const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function validSessionPayload(uid, offsetMs = 5000) {
  const ts = new Date(Date.now() - offsetMs);
  return {
    userId: uid,
    strainName: "Blue Dream",
    strainType: "Hybrid",
    method: "Vape",
    thcPercent: 21.5,
    cbdPercent: 0.4,
    dosage: "2 puffs",
    intention: "Create",
    setting: "Solo",
    moodBefore: 3,
    moodAfter: 5,
    feelingRating: 8,
    timeOfDay: "Evening",
    sessionTimestampMillis: ts.getTime(),
    hitCount: 4,
    moments: [{ timestampSeconds: 185, note: "Sunset hit right as the music started" }],
    spotId: "spot_1",
    spotName: "Cedar Overlook",
    terpenes: ["Myrcene", "Pinene"],
    aromas: ["Berry", "Pine"],
    effects: ["Relaxed", "Creative"],
    sideEffects: ["Dry Mouth"],
    rating: 5,
    durationSeconds: 900,
    notes: "Smooth evening wind-down.",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validStashPayload(uid, offsetMs = 5000) {
  const ts = new Date(Date.now() - offsetMs);
  return {
    userId: uid,
    name: "Granddaddy Purple",
    strainType: "Indica",
    thcPercent: 22.0,
    cbdPercent: 0.2,
    terpenes: ["Myrcene", "Caryophyllene"],
    aromas: ["Berry", "Earthy"],
    favorite: true,
    inStock: true,
    notes: "Great before sleep.",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validSpotPayload(uid, offsetMs = 5000) {
  const ts = new Date(Date.now() - offsetMs);
  return {
    userId: uid,
    name: "Cedar Overlook",
    latitude: 37.7749,
    longitude: -122.4194,
    notes: "Quiet bench facing the bay",
    favorite: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validCardPayload(uid, offsetMs = 5000) {
  const ts = new Date(Date.now() - offsetMs);
  return {
    userId: uid,
    strainName: "Blue Dream",
    strainType: "Hybrid",
    effects: ["Creative", "Relaxed", "Uplifted"],
    terpenes: ["Myrcene", "Pinene"],
    thcLabel: "17–24% THC",
    rarityTier: "Ultra Rare",
    cardSeed: 4242,
    unlockedAt: ts,
  };
}

function validCommunityPostPayload(uid, offsetMs = 5000) {
  const ts = new Date(Date.now() - offsetMs);
  return {
    authorId: uid,
    authorName: "Alice",
    strainName: "Blue Dream",
    strainType: "Hybrid",
    effects: ["Creative", "Relaxed"],
    hitCount: 3,
    moodBefore: 3,
    moodAfter: 5,
    caption: "Calm sunset session on the porch.",
    spotName: "Back Porch",
    hasLocation: true,
    latitude: 37.77,
    longitude: -122.42,
    areaLabel: "San Francisco",
    mediaType: "NONE",
    thumbnailBase64: "",
    localMediaUri: "",
    likeCount: 0,
    createdAt: ts,
  };
}

test("Unauthenticated user cannot read or write any collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/sessions`).get());
  await assertFails(
    unauthDb.collection(`users/${ALICE_UID}/sessions`).doc("s1").set(validSessionPayload(ALICE_UID))
  );
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/stash`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/spots`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/cards`).get());
  await assertFails(unauthDb.collection("communityPosts").get());
  await assertFails(unauthDb.doc(`users/${ALICE_UID}/settings/wellness`).get());
});

test("Authenticated owner: valid session with hits, moments, and spot succeeds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb.collection(`users/${ALICE_UID}/sessions`).doc("s1");

  await assertSucceeds(ref.set(validSessionPayload(ALICE_UID)));
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/sessions`).get());
  await assertSucceeds(
    ref.update({
      rating: 4,
      hitCount: 5,
      notes: "Updated reflection",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(ref.delete());
});

test("Session rejects @DocumentId id key, ghost fields, future timestamp, and invalid bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/sessions`).doc("s_id").set({
      id: "s_id",
      ...validSessionPayload(ALICE_UID),
    })
  );

  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/sessions`).doc("s_ghost").set({
      ...validSessionPayload(ALICE_UID),
      isAdmin: true,
    })
  );

  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/sessions`).doc("s_future").set({
      ...validSessionPayload(ALICE_UID),
      createdAt: new Date(Date.now() + 60000),
    })
  );

  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/sessions`).doc("s_rating").set({
      ...validSessionPayload(ALICE_UID),
      rating: 6,
    })
  );

  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/sessions`).doc("s_type").set({
      ...validSessionPayload(ALICE_UID),
      strainType: "Unknown",
    })
  );
});

test("Session rejects immutable createdAt or userId modification on update", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb.collection(`users/${ALICE_UID}/sessions`).doc("s1");
  await assertSucceeds(ref.set(validSessionPayload(ALICE_UID, 20000)));

  await assertFails(
    ref.update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    ref.update({
      userId: BOB_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Cross-user isolation blocks Bob from Alice sessions, stash, spots, cards, and settings", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const adminDb = context.firestore();
    await adminDb.collection(`users/${ALICE_UID}/sessions`).doc("s1").set(validSessionPayload(ALICE_UID));
    await adminDb.collection(`users/${ALICE_UID}/stash`).doc("st1").set(validStashPayload(ALICE_UID));
    await adminDb.collection(`users/${ALICE_UID}/spots`).doc("sp1").set(validSpotPayload(ALICE_UID));
    await adminDb.collection(`users/${ALICE_UID}/cards`).doc("c1").set(validCardPayload(ALICE_UID));
    await adminDb.doc(`users/${ALICE_UID}/settings/wellness`).set({
      userId: ALICE_UID,
      weeklySessionGoal: 5,
      tBreakActive: false,
      tBreakGoalDays: 7,
      updatedAt: new Date(Date.now() - 5000),
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection(`users/${ALICE_UID}/sessions`).get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/spots`).get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/cards`).get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/sessions`).doc("s1").update({ notes: "Hijack" }));
  await assertFails(bobDb.collection(`users/${ALICE_UID}/stash`).doc("st1").delete());
  await assertFails(bobDb.doc(`users/${ALICE_UID}/settings/wellness`).get());
});

test("Owner can manage SmokeSpots and CollectibleCards with strict coordinate & rarity validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const spotRef = aliceDb.collection(`users/${ALICE_UID}/spots`).doc("sp1");
  await assertSucceeds(spotRef.set(validSpotPayload(ALICE_UID)));
  await assertSucceeds(spotRef.update({ name: "Oak Ridge", updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/spots`).doc("sp_bad").set({
      ...validSpotPayload(ALICE_UID),
      latitude: 145,
    })
  );

  const cardRef = aliceDb.collection(`users/${ALICE_UID}/cards`).doc("c1");
  await assertSucceeds(cardRef.set(validCardPayload(ALICE_UID)));
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/cards`).doc("c_bad").set({
      ...validCardPayload(ALICE_UID),
      rarityTier: "BogusTier",
    })
  );
});

test("Community posts allow signed-in reads, author create/delete, single-step likes, and reports", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const postRefAlice = aliceDb.collection("communityPosts").doc("post1");
  const postRefBob = bobDb.collection("communityPosts").doc("post1");

  await assertSucceeds(postRefAlice.set(validCommunityPostPayload(ALICE_UID)));
  await assertSucceeds(bobDb.collection("communityPosts").get());

  // Bob cannot delete Alice's post or modify caption
  await assertFails(postRefBob.delete());
  await assertFails(postRefBob.update({ caption: "Edited by Bob" }));

  // Bob can increment likeCount by +1 and write own like/report doc
  await assertSucceeds(postRefBob.update({ likeCount: 1 }));
  await assertSucceeds(
    postRefBob.collection("likes").doc(BOB_UID).set({
      userId: BOB_UID,
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    postRefBob.collection("reports").doc(BOB_UID).set({
      userId: BOB_UID,
      reason: "Off-topic",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Cannot jump likeCount by +5
  await assertFails(postRefBob.update({ likeCount: 6 }));

  // Author can delete own post
  await assertSucceeds(postRefAlice.delete());
});

test("Stash CRUD and WellnessSettings create/update work for owner only", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const stashRef = aliceDb.collection(`users/${ALICE_UID}/stash`).doc("st1");

  await assertSucceeds(stashRef.set(validStashPayload(ALICE_UID)));
  await assertSucceeds(
    stashRef.update({
      favorite: false,
      inStock: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  const settingsRef = aliceDb.doc(`users/${ALICE_UID}/settings/wellness`);
  await assertSucceeds(
    settingsRef.set({
      userId: ALICE_UID,
      weeklySessionGoal: 4,
      tBreakActive: true,
      tBreakGoalDays: 14,
      tBreakStartedAt: new Date(Date.now() - 2000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    settingsRef.update({
      tBreakActive: false,
      tBreakStartedAt: null,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Owner can follow and unfollow other users while cross-user access is blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const followRef = aliceDb.collection(`users/${ALICE_UID}/following`).doc(BOB_UID);

  await assertSucceeds(
    followRef.set({
      targetUserId: BOB_UID,
      targetName: "Bob",
      createdAt: new Date(Date.now() - 2000),
    })
  );
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/following`).get());

  // Cannot follow yourself
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/following`).doc(ALICE_UID).set({
      targetUserId: ALICE_UID,
      targetName: "Alice",
      createdAt: new Date(Date.now() - 2000),
    })
  );

  // Bob cannot read or write Alice's following list
  await assertFails(bobDb.collection(`users/${ALICE_UID}/following`).get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/following`).doc(BOB_UID).delete());

  // Alice can unfollow Bob
  await assertSucceeds(followRef.delete());
});

test("Community posts reject out-of-range coordinates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("communityPosts").doc("post_bad_lat").set({
      ...validCommunityPostPayload(ALICE_UID),
      latitude: 120,
    })
  );
});

test("User profiles are owner-writable, readable by signed-in members, and enforce bounds", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);
  const validProfile = {
    userId: ALICE_UID,
    displayName: "Alice Green",
    handle: "alicevibes",
    bio: "Chasing citrus terpenes and sunset views.",
    statusText: "Vinyl & evening tea",
    avatarEmoji: "🌿",
    avatarPhotoBase64: "",
    orbitingEmojis: ["✨", "🌙", "🎧"],
    bannerTheme: "TWILIGHT",
    accentTheme: "SAGE",
    avatarFrame: "GLOW",
    favoriteStrain: "Blue Dream",
    preferredMethod: "Vape",
    vibeTags: ["Night Owl", "Terp Hunter"],
    updatedAt: ts,
  };

  // Owner can create & update
  await assertSucceeds(aliceDb.collection("userProfiles").doc(ALICE_UID).set(validProfile));
  await assertSucceeds(
    aliceDb.collection("userProfiles").doc(ALICE_UID).update({
      bio: "Updated chill bio",
      orbitingEmojis: ["🌿", "🔥", "🌙", "✨"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Other signed-in user can read, but cannot modify or delete
  await assertSucceeds(bobDb.collection("userProfiles").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("userProfiles").doc(ALICE_UID).update({ bio: "hacked" }));
  await assertFails(bobDb.collection("userProfiles").doc(ALICE_UID).delete());

  // Unauthenticated user cannot read
  await assertFails(unauthDb.collection("userProfiles").doc(ALICE_UID).get());

  // Rejects >6 orbiting emojis or invalid bannerTheme
  await assertFails(
    aliceDb.collection("userProfiles").doc(ALICE_UID).set({
      ...validProfile,
      orbitingEmojis: ["1", "2", "3", "4", "5", "6", "7"],
    })
  );
  await assertFails(
    aliceDb.collection("userProfiles").doc(ALICE_UID).set({
      ...validProfile,
      bannerTheme: "INVALID_THEME",
    })
  );
});

test("News preferences allow owner CRUD, block cross-user access, and validate topics", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const newsRefAlice = aliceDb.doc(`users/${ALICE_UID}/settings/news`);

  await assertSucceeds(
    newsRefAlice.set({
      userId: ALICE_UID,
      followedTopics: ["POLICY", "STRAINS"],
      followedSources: ["Leafly News", "NORML"],
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  await assertSucceeds(newsRefAlice.get());
  await assertSucceeds(
    newsRefAlice.update({
      followedTopics: ["SCIENCE"],
      followedSources: ["Marijuana Moment"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user and unauthenticated access blocked
  await assertFails(bobDb.doc(`users/${ALICE_UID}/settings/news`).get());
  await assertFails(
    bobDb.doc(`users/${ALICE_UID}/settings/news`).update({
      followedTopics: ["CULTURE"],
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(unauthDb.doc(`users/${ALICE_UID}/settings/news`).get());

  // Rejects invalid topic enum values and ghost fields
  await assertFails(
    newsRefAlice.set({
      userId: ALICE_UID,
      followedTopics: ["INVALID_TOPIC"],
      followedSources: [],
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    newsRefAlice.set({
      userId: ALICE_UID,
      followedTopics: ["POLICY"],
      followedSources: [],
      extraField: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(newsRefAlice.delete());
});

test("Only verified app maker can set isMaker=true and all 6 card rarities are accepted", async () => {
  const makerUid = "maker_uid";
  const makerDb = testEnv.authenticatedContext(makerUid, {
    email: "rrowe7081@gmail.com",
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const ts = new Date(Date.now() - 1000);
  const baseProfile = (uid, isMaker) => ({
    userId: uid,
    displayName: "Member",
    handle: "handle",
    bio: "",
    statusText: "",
    avatarEmoji: "🌿",
    avatarPhotoBase64: "",
    orbitingEmojis: [],
    bannerTheme: "FOREST",
    accentTheme: "SAGE",
    avatarFrame: "GLOW",
    favoriteStrain: "",
    preferredMethod: "",
    vibeTags: [],
    isMaker,
    updatedAt: ts,
  });

  // Non-maker cannot spoof isMaker: true
  await assertFails(aliceDb.collection("userProfiles").doc(ALICE_UID).set(baseProfile(ALICE_UID, true)));
  await assertSucceeds(aliceDb.collection("userProfiles").doc(ALICE_UID).set(baseProfile(ALICE_UID, false)));

  // Verified maker CAN set isMaker: true
  await assertSucceeds(makerDb.collection("userProfiles").doc(makerUid).set(baseProfile(makerUid, true)));

  // All 6 rarity tiers allowed for same strain
  const rarities = ["Common", "Uncommon", "Rare", "Very Rare", "Mythical", "Legendary"];
  for (const r of rarities) {
    await assertSucceeds(
      makerDb.collection(`users/${makerUid}/cards`).doc(`bd_${r.replace(/\s+/g, "_")}`).set({
        ...validCardPayload(makerUid),
        catalogId: "blue-dream",
        rarityTier: r,
      })
    );
  }
});

test("Card trades enforce OPEN -> PROPOSED -> ACCEPTED -> COMPLETED state machine", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const ts = new Date(Date.now() - 2000);
  const tradeRefAlice = aliceDb.collection("cardTrades").doc("trade1");
  const tradeRefBob = bobDb.collection("cardTrades").doc("trade1");

  const openPayload = {
    status: "OPEN",
    proposerId: ALICE_UID,
    proposerName: "Alice",
    proposerIsMaker: false,
    offeredCardId: "c_alice_1",
    offeredCatalogId: "blue-dream",
    offeredStrainName: "Blue Dream",
    offeredStrainType: "Hybrid",
    offeredRarity: "Rare",
    offeredThcLabel: "17–24% THC",
    offeredCardSeed: 12345,
    offeredEffects: ["Creative"],
    offeredTerpenes: ["Myrcene"],
    wantedNote: "Looking for Northern Lights",
    responderId: "",
    responderName: "",
    responderIsMaker: false,
    responderCardId: "",
    responderCatalogId: "",
    responderStrainName: "",
    responderStrainType: "Hybrid",
    responderRarity: "",
    responderThcLabel: "",
    responderCardSeed: 0,
    responderEffects: [],
    responderTerpenes: [],
    createdAt: ts,
    updatedAt: ts,
  };

  // Non-maker cannot spoof proposerIsMaker
  await assertFails(tradeRefAlice.set({ ...openPayload, proposerIsMaker: true }));
  await assertSucceeds(tradeRefAlice.set(openPayload));

  // Alice cannot propose on her own trade
  await assertFails(
    tradeRefAlice.update({
      status: "PROPOSED",
      responderId: ALICE_UID,
      responderName: "Alice",
      responderIsMaker: false,
      responderCardId: "self",
      responderCatalogId: "og-kush",
      responderStrainName: "OG Kush",
      responderStrainType: "Hybrid",
      responderRarity: "Rare",
      responderThcLabel: "19–26% THC",
      responderCardSeed: 222,
      responderEffects: ["Relaxed"],
      responderTerpenes: ["Limonene"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob proposes swap
  await assertSucceeds(
    tradeRefBob.update({
      status: "PROPOSED",
      responderId: BOB_UID,
      responderName: "Bob",
      responderIsMaker: false,
      responderCardId: "c_bob_1",
      responderCatalogId: "northern-lights",
      responderStrainName: "Northern Lights",
      responderStrainType: "Indica",
      responderRarity: "Very Rare",
      responderThcLabel: "16–21% THC",
      responderCardSeed: 999,
      responderEffects: ["Sleepy"],
      responderTerpenes: ["Myrcene"],
      updatedAt: new Date(Date.now() - 900),
    })
  );

  // Bob cannot self-accept Alice's trade
  await assertFails(tradeRefBob.update({ status: "ACCEPTED", updatedAt: new Date(Date.now() - 800) }));

  // Alice accepts
  await assertSucceeds(tradeRefAlice.update({ status: "ACCEPTED", updatedAt: new Date(Date.now() - 700) }));

  // Bob claims & completes
  await assertSucceeds(tradeRefBob.update({ status: "COMPLETED", updatedAt: new Date(Date.now() - 500) }));
});

test("Card trades enforce 1-3 card bundles, direct invite isolation, turn-based counters, and kudos", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const charlieDb = testEnv.authenticatedContext("charlie_uid", { email: "charlie@example.com", email_verified: true }).firestore();
  const ts = new Date(Date.now() - 3000);
  const mkItem = (id, name, rarity) => ({
    cardId: id,
    catalogId: name.toLowerCase().replace(/\s+/g, "-"),
    strainName: name,
    strainType: "Hybrid",
    rarityTier: rarity,
    thcLabel: "20% THC",
    cardSeed: 100,
    effects: ["Calm"],
    terpenes: ["Myrcene"],
  });

  const directTradeAlice = aliceDb.collection("cardTrades").doc("direct_bundle");
  const directTradeBob = bobDb.collection("cardTrades").doc("direct_bundle");
  const directTradeCharlie = charlieDb.collection("cardTrades").doc("direct_bundle");

  const bundlePayload = {
    status: "OPEN",
    proposerId: ALICE_UID,
    proposerName: "Alice",
    proposerIsMaker: false,
    targetUserId: BOB_UID,
    targetUserName: "Bob",
    offeredCardId: "a1",
    offeredCatalogId: "blue-dream",
    offeredStrainName: "Blue Dream",
    offeredStrainType: "Hybrid",
    offeredRarity: "Rare",
    offeredThcLabel: "20% THC",
    offeredCardSeed: 100,
    offeredEffects: ["Calm"],
    offeredTerpenes: ["Myrcene"],
    offeredCards: [mkItem("a1", "Blue Dream", "Rare"), mkItem("a2", "OG Kush", "Uncommon")],
    wantedNote: "Direct bundle for Bob",
    responderId: "",
    responderName: "",
    responderIsMaker: false,
    responderCardId: "",
    responderCatalogId: "",
    responderStrainName: "",
    responderStrainType: "Hybrid",
    responderRarity: "",
    responderThcLabel: "",
    responderCardSeed: 0,
    responderEffects: [],
    responderTerpenes: [],
    responderCards: [],
    lastActorId: ALICE_UID,
    acceptedById: "",
    roundCount: 0,
    negotiationNote: "",
    kudosByProposer: false,
    kudosByResponder: false,
    createdAt: ts,
    updatedAt: ts,
  };

  // Reject >3 cards in bundle
  await assertFails(
    directTradeAlice.set({
      ...bundlePayload,
      offeredCards: [
        mkItem("1", "Blue Dream", "Common"),
        mkItem("2", "OG Kush", "Common"),
        mkItem("3", "Runtz", "Common"),
        mkItem("4", "Gelato", "Common"),
      ],
    })
  );
  await assertSucceeds(directTradeAlice.set(bundlePayload));

  const bobOffer = {
    status: "PROPOSED",
    responderId: BOB_UID,
    responderName: "Bob",
    responderIsMaker: false,
    responderCardId: "b1",
    responderCatalogId: "runtz",
    responderStrainName: "Runtz",
    responderStrainType: "Hybrid",
    responderRarity: "Very Rare",
    responderThcLabel: "24% THC",
    responderCardSeed: 300,
    responderEffects: ["Euphoric"],
    responderTerpenes: ["Limonene"],
    responderCards: [mkItem("b1", "Runtz", "Very Rare")],
    lastActorId: BOB_UID,
    roundCount: 1,
    negotiationNote: "How about Runtz Very Rare?",
    updatedAt: new Date(Date.now() - 2500),
  };

  // Charlie cannot hijack Bob's direct invite
  await assertFails(directTradeCharlie.update({ ...bobOffer, responderId: "charlie_uid", lastActorId: "charlie_uid" }));
  await assertSucceeds(directTradeBob.update(bobOffer));

  // Alice counters with 3 cards (round 2)
  await assertSucceeds(
    directTradeAlice.update({
      status: "COUNTERED",
      offeredCards: [mkItem("a1", "Blue Dream", "Rare"), mkItem("a2", "OG Kush", "Uncommon"), mkItem("a3", "Mimosa", "Common")],
      lastActorId: ALICE_UID,
      roundCount: 2,
      negotiationNote: "Added Mimosa!",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Alice cannot immediately counter or accept her own counter
  await assertFails(directTradeAlice.update({ status: "ACCEPTED", acceptedById: ALICE_UID, updatedAt: new Date(Date.now() - 1800) }));

  // Bob accepts Alice's counter
  await assertSucceeds(directTradeBob.update({ status: "ACCEPTED", acceptedById: BOB_UID, updatedAt: new Date(Date.now() - 1500) }));

  // Bob cannot also claim his own acceptance; Alice claims
  await assertFails(directTradeBob.update({ status: "COMPLETED", updatedAt: new Date(Date.now() - 1200) }));
  await assertSucceeds(directTradeAlice.update({ status: "COMPLETED", updatedAt: new Date(Date.now() - 1000) }));

  // One-way kudos flip
  await assertSucceeds(directTradeAlice.update({ kudosByProposer: true, updatedAt: new Date(Date.now() - 800) }));
  await assertFails(directTradeAlice.update({ kudosByProposer: false, updatedAt: new Date(Date.now() - 600) }));
});

test("Wonder Trades allow WAITING -> MATCHED -> CLAIMED and block self-match", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);
  const cardA = {
    cardId: "wa1",
    catalogId: "blue-dream",
    strainName: "Blue Dream",
    strainType: "Hybrid",
    rarityTier: "Rare",
    thcLabel: "20% THC",
    cardSeed: 12,
    effects: ["Calm"],
    terpenes: ["Myrcene"],
  };
  const cardB = { ...cardA, cardId: "wb1", catalogId: "purple-haze", strainName: "Purple Haze", rarityTier: "Mythical" };
  const refA = aliceDb.collection("wonderTrades").doc("cap1");
  const refB = bobDb.collection("wonderTrades").doc("cap1");

  await assertSucceeds(
    refA.set({
      status: "WAITING",
      senderId: ALICE_UID,
      senderName: "Alice",
      senderIsMaker: false,
      senderCard: cardA,
      matcherId: "",
      matcherName: "",
      matcherIsMaker: false,
      matcherCard: null,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Alice cannot match her own capsule
  await assertFails(
    refA.update({
      status: "MATCHED",
      matcherId: ALICE_UID,
      matcherName: "Alice",
      matcherIsMaker: false,
      matcherCard: cardB,
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // Bob matches, Alice claims
  await assertSucceeds(
    refB.update({
      status: "MATCHED",
      matcherId: BOB_UID,
      matcherName: "Bob",
      matcherIsMaker: false,
      matcherCard: cardB,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(refB.update({ status: "CLAIMED", updatedAt: new Date(Date.now() - 800) }));
  await assertSucceeds(refA.update({ status: "CLAIMED", updatedAt: new Date(Date.now() - 500) }));
});

test("Weekly packProgress and single-step profile tradeKudos increment enforce rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  const packRefAlice = aliceDb.doc(`users/${ALICE_UID}/settings/packProgress`);
  await assertSucceeds(
    packRefAlice.set({
      userId: ALICE_UID,
      checkInDays: ["2026-12-01", "2026-12-02"],
      lastCheckInDay: "2026-12-02",
      weeksCompleted: 1,
      unopenedPacks: ["DAILY", "VINTAGE_70S"],
      updatedAt: ts,
    })
  );
  // Reject invalid pack type & cross-user read
  await assertFails(packRefAlice.update({ unopenedPacks: ["BOGUS_PACK"], updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(bobDb.doc(`users/${ALICE_UID}/settings/packProgress`).get());

  // Profile wishlist & +1 tradeKudos from Bob
  const profAlice = aliceDb.collection("userProfiles").doc(ALICE_UID);
  const profAliceAsBob = bobDb.collection("userProfiles").doc(ALICE_UID);
  await assertSucceeds(
    profAlice.set({
      userId: ALICE_UID,
      displayName: "Alice",
      handle: "alice",
      bio: "",
      statusText: "",
      avatarEmoji: "🌿",
      avatarPhotoBase64: "",
      orbitingEmojis: [],
      bannerTheme: "FOREST",
      accentTheme: "SAGE",
      avatarFrame: "GLOW",
      favoriteStrain: "",
      preferredMethod: "",
      vibeTags: [],
      isMaker: false,
      wishlistKeys: ["blue-dream_LEGENDARY"],
      completedTrades: 2,
      tradeStreak: 1,
      lastTradeDay: "2026-12-05",
      tradeKudos: 0,
      updatedAt: ts,
    })
  );
  await assertSucceeds(profAliceAsBob.update({ tradeKudos: 1, updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(profAliceAsBob.update({ tradeKudos: 5, updatedAt: new Date(Date.now() - 500) }));
});



