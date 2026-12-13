# T-266 – Confirm Drive recording uploads

A resumable recording upload must use the byte range acknowledged by Drive. A `308` response reports a contiguous prefix; it does not mean the requested chunk, or the whole file, was saved. The uploader now advances only to that prefix, limits repeated non-progress responses, and treats the upload as complete only after a `200` or `201` response. A final zero-byte status request asks Drive to confirm completion when all bytes have been acknowledged.

The stored recording and Drive file naming are unchanged. The new pure `DriveLogic.acknowledged` helper rejects malformed or over-claimed ranges. `DriveLogicTest` covers missing, partial, complete, malformed and impossible acknowledgements. A live Drive upload remains to be verified on a device.
