USE [PackageTransportSystem]
go

CREATE TRIGGER [TR_TransportOffer_AcceptAnOffer]
ON [TransportOffer]
AFTER DELETE
AS
BEGIN
	DECLARE @IdPack INT

	SELECT @IdPack = [IdPack]
	FROM [deleted]

	DELETE FROM [TransportOffer]
	WHERE [IdPack] = @IdPack
END
go
