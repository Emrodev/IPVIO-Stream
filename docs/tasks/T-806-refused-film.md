# T-789: a film the provider refuses for a moment

## Problem

A film in the Kids profile stopped and did not start again for a while. One HTTP 406 from the provider was seen in the system
log; about 20 s later the same app played. That it is a temporary refusal (for example the old connection still being
counted) is likely, not proven. The first stall was not captured.

In 1.7 a movie got 3 retries within about 9 s, 406 counted towards marking the title as broken, and the simple player of the
Kids profile showed neither the retry message nor the loading sign between two tries.

## Change

- Movie, episode or catch-up, provider's own server, 406 or a connection limit answer: pauses of 5, 10 and 15 s.
- 406 does not count towards "broken" any more, for channels too.
- Simple player (Kids profile and Simple Mode): the loading sign stays during the retries; at the end the provider's answer
  stands under the message, and the way back takes 10 s instead of 6 s. This applies to channels as well.
- The retry pauses of live TV are unchanged.

## Cost

A title that answers 406 for good is reported after about 30 s instead of about 9 s (a title with a second source switches that
much later), and gets no "broken" badge.

## Not tested

A real provider, a real device.
